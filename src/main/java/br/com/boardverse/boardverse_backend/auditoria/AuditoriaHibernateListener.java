package br.com.boardverse.boardverse_backend.auditoria;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.event.spi.PostUpdateEventListener;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.type.Type;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.CartaoEntity;
import br.com.boardverse.boardverse_backend.database.model.LogTransacaoEntity;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditoriaHibernateListener implements PostInsertEventListener, PostUpdateEventListener {

    private static final String SQL_INSERT = "INSERT INTO log_transacao "
            + "(data_hora, usuario, operacao, entidade, entidade_id, campos_alterados, dados_anteriores, dados_novos) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private final EntityManagerFactory entityManagerFactory;
    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @PostConstruct
    void registrar() {
        EventListenerRegistry registry = entityManagerFactory.unwrap(SessionFactoryImplementor.class)
                .getServiceRegistry().getService(EventListenerRegistry.class);
        registry.appendListeners(EventType.POST_INSERT, this);
        registry.appendListeners(EventType.POST_UPDATE, this);
    }

    @Override
    public void onPostInsert(PostInsertEvent event) {
        if (ignorar(event.getEntity())) {
            return;
        }
        gravar("INSERCAO", event.getPersister(), event.getId(), null, null,
                paraMapa(event.getPersister(), event.getEntity(), event.getState()));
    }

    @Override
    public void onPostUpdate(PostUpdateEvent event) {
        if (ignorar(event.getEntity())) {
            return;
        }
        EntityPersister persister = event.getPersister();
        List<String> alterados = new ArrayList<>();
        if (event.getDirtyProperties() != null) {
            for (int i : event.getDirtyProperties()) {
                if (!persister.getPropertyTypes()[i].isCollectionType()) {
                    alterados.add(persister.getPropertyNames()[i]);
                }
            }
        }
        if (alterados.isEmpty() && event.getDirtyProperties() != null) {
            return;
        }
        gravar("ALTERACAO", persister, event.getId(), alterados,
                event.getOldState() == null ? null : paraMapa(persister, event.getEntity(), event.getOldState()),
                paraMapa(persister, event.getEntity(), event.getState()));
    }

    @Override
    public boolean requiresPostCommitHandling(EntityPersister persister) {
        return false;
    }

    private boolean ignorar(Object entidade) {
        return entidade instanceof LogTransacaoEntity;
    }

    private void gravar(String operacao, EntityPersister persister, Object id, List<String> alterados,
            Map<String, Object> anteriores, Map<String, Object> novos) {
        try {
            jdbcTemplate.update(SQL_INSERT,
                    Timestamp.valueOf(LocalDateTime.now()),
                    UsuarioAuditoriaContext.atual(),
                    operacao,
                    nomeSimples(persister.getEntityName()),
                    id == null ? null : String.valueOf(id),
                    alterados == null ? null : String.join(",", alterados),
                    anteriores == null ? null : jsonMapper.writeValueAsString(anteriores),
                    jsonMapper.writeValueAsString(novos));
        } catch (RuntimeException e) {
            log.error("Falha ao registrar log de transação de {} #{}", persister.getEntityName(), id, e);
        }
    }

    private Map<String, Object> paraMapa(EntityPersister persister, Object entidade, Object[] estado) {
        String[] nomes = persister.getPropertyNames();
        Type[] tipos = persister.getPropertyTypes();
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i < nomes.length; i++) {
            if (tipos[i].isCollectionType()) {
                continue;
            }
            Object valor = estado[i];
            if (valor != null && tipos[i].isEntityType()) {
                valor = idDe(valor);
            } else if (valor != null && tipos[i].isComponentType()) {
                valor = jsonMapper.convertValue(valor, Map.class);
            }
            mapa.put(nomes[i], mascarar(entidade, nomes[i], valor));
        }
        return mapa;
    }

    private Object mascarar(Object entidade, String propriedade, Object valor) {
        if (valor == null) {
            return null;
        }
        String nome = propriedade.toLowerCase();
        if (nome.contains("senha") || nome.contains("cvv") || nome.contains("codigoseguranca")) {
            return "***";
        }
        if (entidade instanceof CartaoEntity && nome.equals("numero")) {
            String numero = valor.toString();
            return "**** **** **** " + (numero.length() > 4 ? numero.substring(numero.length() - 4) : numero);
        }
        return valor;
    }

    private Object idDe(Object entidadeAssociada) {
        try {
            return entidadeAssociada.getClass().getMethod("getId").invoke(entidadeAssociada);
        } catch (ReflectiveOperationException e) {
            return entidadeAssociada.toString();
        }
    }

    private String nomeSimples(String entityName) {
        String simples = entityName.substring(entityName.lastIndexOf('.') + 1);
        return simples.endsWith("Entity") ? simples.substring(0, simples.length() - "Entity".length()) : simples;
    }
}

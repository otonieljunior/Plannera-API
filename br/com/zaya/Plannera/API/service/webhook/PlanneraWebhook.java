package br.com.zaya.Plannera.API.service.webhook;

import br.com.zaya.Plannera.API.domain.TipoRegistro;
import br.com.zaya.Plannera.API.model.ItemPlannera;
import java.util.List;
import java.util.Map;

public interface PlanneraWebhook {
  void enviar(Map<String, List<ItemPlannera>> paramMap, TipoRegistro paramTipoRegistro) throws Exception;
}


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\service\webhook\PlanneraWebhook.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
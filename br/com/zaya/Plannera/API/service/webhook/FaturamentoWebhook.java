/*    */ package br.com.zaya.Plannera.API.service.webhook;
/*    */ 
/*    */ import br.com.zaya.Plannera.API.domain.TipoRegistro;
/*    */ import br.com.zaya.Plannera.API.model.ItemPlannera;
/*    */ import br.com.zaya.Plannera.API.service.http.HttpPlanneraClient;
/*    */ import java.util.List;
/*    */ import java.util.Map;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class FaturamentoWebhook
/*    */   implements PlanneraWebhook
/*    */ {
/* 15 */   private final HttpPlanneraClient client = new HttpPlanneraClient();
/*    */ 
/*    */   
/*    */   public void enviar(Map<String, List<ItemPlannera>> porPonto, TipoRegistro tipo) throws Exception {
/* 19 */     this.client.enviar(porPonto, tipo);
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\service\webhook\FaturamentoWebhook.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
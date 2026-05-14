/*    */ package br.com.zaya.Plannera.Consolidador.view;
/*    */ 
/*    */ import br.com.zaya.Plannera.Consolidador.controller.ConsPlanneraController;
/*    */ import br.com.zaya.Plannera.util.ZayaLogger;
/*    */ import org.cuckoo.core.ScheduledAction;
/*    */ import org.cuckoo.core.ScheduledActionContext;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ConsolidaDados
/*    */   implements ScheduledAction
/*    */ {
/*    */   public void onTime(ScheduledActionContext scheduledActionContext) {
/*    */     try {
/* 20 */       ZayaLogger.info(ConsolidaDados.class.getSimpleName(), "Iniciando a consolidaÃ§Ã£o de dados...");
/*    */       
/* 22 */       ConsPlanneraController controller = new ConsPlanneraController();
/* 23 */       controller.executar();
/*    */       
/* 25 */       ZayaLogger.info(ConsolidaDados.class.getSimpleName(), "ConsolidaÃ§Ã£o executada com sucesso.");
/* 26 */       ZayaLogger.separador();
/* 27 */     } catch (Exception e) {
/* 28 */       e.printStackTrace();
/* 29 */       ZayaLogger.info(ConsolidaDados.class.getSimpleName(), "Erro ao executar a consolidaÃ§Ã£o: " + e.getMessage());
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\view\ConsolidaDados.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
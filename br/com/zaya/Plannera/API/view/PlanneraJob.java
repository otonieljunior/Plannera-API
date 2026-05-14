/*    */ package br.com.zaya.Plannera.API.view;
/*    */ 
/*    */ import br.com.zaya.Plannera.API.controller.PlanneraController;
/*    */ import org.cuckoo.core.ScheduledAction;
/*    */ import org.cuckoo.core.ScheduledActionContext;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PlanneraJob
/*    */   implements ScheduledAction
/*    */ {
/*    */   public void onTime(ScheduledActionContext scheduledActionContext) {
/*    */     try {
/* 18 */       PlanneraController planneraController = new PlanneraController();
/* 19 */       planneraController.executarIntegracao();
/*    */     }
/* 21 */     catch (Exception e) {
/* 22 */       StackTraceElement[] trace = e.getStackTrace();
/* 23 */       e.printStackTrace();
/* 24 */       throw e;
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\view\PlanneraJob.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
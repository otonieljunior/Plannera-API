/*    */ package br.com.zaya.Plannera.API.controller;
/*    */ 
/*    */ import br.com.zaya.Plannera.API.service.PlanneraService;
/*    */ import br.com.zaya.Plannera.util.ZayaLogger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PlanneraController
/*    */ {
/* 11 */   private final PlanneraService service = new PlanneraService();
/*    */ 
/*    */   
/*    */   public void executarIntegracao() {
/* 15 */     ZayaLogger.info(PlanneraController.class.getSimpleName(), "PlanneraIntegration Controller executando...");
/*    */     
/* 17 */     this.service.enviarPendentesAgrupado();
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\controller\PlanneraController.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
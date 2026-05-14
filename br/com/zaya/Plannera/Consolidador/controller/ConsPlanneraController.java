/*    */ package br.com.zaya.Plannera.Consolidador.controller;
/*    */ 
/*    */ import br.com.zaya.Plannera.Consolidador.service.ConsPlanneraService;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ConsPlanneraController
/*    */ {
/*    */   public void executar() {
/* 12 */     ConsPlanneraService service = new ConsPlanneraService();
/*    */     try {
/* 14 */       service.consolidar();
/*    */     }
/* 16 */     catch (Exception e) {
/* 17 */       e.printStackTrace();
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\controller\ConsPlanneraController.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
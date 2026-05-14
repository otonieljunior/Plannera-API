/*    */ package br.com.zaya.Plannera.Consolidador.view;
/*    */ 
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.zaya.Plannera.Consolidador.controller.ConsPlanneraController;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class BtnConsolidaDados
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao contexto) throws Exception {
/*    */     try {
/* 18 */       ConsPlanneraController controller = new ConsPlanneraController();
/* 19 */       controller.executar();
/*    */     }
/* 21 */     catch (Exception e) {
/* 22 */       e.printStackTrace();
/* 23 */       throw new Exception("Erro ao executar a consolidaÃ§Ã£o: " + e.getMessage());
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\view\BtnConsolidaDados.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
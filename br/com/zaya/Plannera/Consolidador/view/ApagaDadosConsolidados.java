/*    */ package br.com.zaya.Plannera.Consolidador.view;
/*    */ 
/*    */ import br.com.sankhya.jape.core.JapeSession;
/*    */ import br.com.zaya.Plannera.Consolidador.repository.ConsPlanneraRepository;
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
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ApagaDadosConsolidados
/*    */   implements ScheduledAction
/*    */ {
/*    */   private static final int DIAS_RETENCAO_SUCESSO = 4;
/*    */   
/*    */   public void onTime(ScheduledActionContext scheduledActionContext) {
/* 27 */     JapeSession.SessionHandle hnd = null;
/*    */     try {
/* 29 */       hnd = JapeSession.open();
/* 30 */       ConsPlanneraRepository repository = new ConsPlanneraRepository();
/* 31 */       repository.removerSucessoAntigo(4);
/*    */     }
/* 33 */     catch (Exception e) {
/* 34 */       e.printStackTrace();
/*    */     } finally {
/*    */       
/* 37 */       JapeSession.close(hnd);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\view\ApagaDadosConsolidados.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
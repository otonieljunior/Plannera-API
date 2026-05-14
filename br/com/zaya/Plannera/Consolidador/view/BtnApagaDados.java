/*    */ package br.com.zaya.Plannera.Consolidador.view;
/*    */ 
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.jape.core.JapeSession;
/*    */ import br.com.zaya.Plannera.Consolidador.repository.ConsPlanneraRepository;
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
/*    */ public class BtnApagaDados
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   private static final int DIAS_RETENCAO_SUCESSO = 2;
/*    */   
/*    */   public void doAction(ContextoAcao contexto) throws Exception {
/* 27 */     JapeSession.SessionHandle hnd = null;
/*    */     try {
/* 29 */       hnd = JapeSession.open();
/* 30 */       ConsPlanneraRepository repository = new ConsPlanneraRepository();
/* 31 */       repository.removerSucessoAntigo(2);
/* 32 */       contexto.setMensagemRetorno("Limpeza executada: removidos apenas SUCESSO com mais de 2 dias.");
/*    */     }
/* 34 */     catch (Exception e) {
/* 35 */       e.printStackTrace();
/* 36 */       throw e;
/*    */     } finally {
/*    */       
/* 39 */       JapeSession.close(hnd);
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\view\BtnApagaDados.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
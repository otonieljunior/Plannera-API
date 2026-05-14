/*    */ package br.com.zaya.Plannera.API.view;
/*    */ 
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ import br.com.zaya.Plannera.API.controller.PlanneraController;
/*    */ import br.com.zaya.Plannera.util.ZayaLogger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PlanneraIntegration
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao contexto) throws Exception {
/*    */     try {
/* 21 */       Registro[] arrayOfRegistro = contexto.getLinhas();
/* 22 */       if (arrayOfRegistro != null && arrayOfRegistro.length > 0) {
/* 23 */         for (Registro consultaProd : arrayOfRegistro) {
/*    */           
/* 25 */           ZayaLogger.info(AcaoRotinaJava.class.getSimpleName(), "PlanneraIntegration executando...");
/*    */           
/* 27 */           PlanneraController planneraController = new PlanneraController();
/* 28 */           planneraController.executarIntegracao();
/*    */         } 
/* 30 */         contexto.setMensagemRetorno("Processo Finalizado, examinar os logs");
/*    */       }
/*    */     
/* 33 */     } catch (Exception e) {
/* 34 */       StackTraceElement[] trace = e.getStackTrace();
/* 35 */       contexto.setMensagemRetorno("Erro ao processar a aÃ§Ã£o: \nLocal: " + trace[0].getClassName() + "." + trace[0].getMethodName() + " (linha " + trace[0].getLineNumber() + ")");
/* 36 */       e.printStackTrace();
/* 37 */       throw e;
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\view\PlanneraIntegration.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
/*    */ package br.com.zaya.Plannera.API.domain;
/*    */ 
/*    */ 
/*    */ 
/*    */ public enum TipoRegistro
/*    */ {
/*  7 */   ESTOQUE("PosicaoEstoque"),
/*  8 */   TRANSITO("EstoqueTransito"),
/*  9 */   FATURAMENTO("EstoqueFaturamento"),
/* 10 */   FATURAMENTO_INTERNACIONAL("EstoqueFaturamento");
/*    */   
/*    */   private final String entidade;
/*    */   
/*    */   TipoRegistro(String entidade) {
/* 15 */     this.entidade = entidade;
/*    */   }
/*    */   
/*    */   public String getEntidade() {
/* 19 */     return this.entidade;
/*    */   }
/*    */   
/*    */   public static TipoRegistro from(String valor) {
/* 23 */     return valueOf(valor.toUpperCase());
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\domain\TipoRegistro.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
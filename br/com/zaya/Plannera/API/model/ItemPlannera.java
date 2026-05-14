/*    */ package br.com.zaya.Plannera.API.model;
/*    */ 
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ItemPlannera
/*    */ {
/*    */   private String pontoCd;
/*    */   private String sku;
/*    */   private BigDecimal pedido;
/*    */   private BigDecimal maximo;
/*    */   private BigDecimal faturamento;
/*    */   private String tipoRegistro;
/*    */   
/*    */   public String getPontoCd() {
/* 17 */     return this.pontoCd;
/*    */   }
/*    */   
/*    */   public void setPontoCd(String pontoCd) {
/* 21 */     this.pontoCd = pontoCd;
/*    */   }
/*    */   
/*    */   public String getSku() {
/* 25 */     return this.sku;
/*    */   }
/*    */   
/*    */   public void setSku(String sku) {
/* 29 */     this.sku = sku;
/*    */   }
/*    */   
/*    */   public BigDecimal getPedido() {
/* 33 */     return this.pedido;
/*    */   }
/*    */   
/*    */   public void setPedido(BigDecimal pedido) {
/* 37 */     this.pedido = pedido;
/*    */   }
/*    */   
/*    */   public BigDecimal getMaximo() {
/* 41 */     return this.maximo;
/*    */   }
/*    */   
/*    */   public void setMaximo(BigDecimal maximo) {
/* 45 */     this.maximo = maximo;
/*    */   }
/*    */   
/*    */   public BigDecimal getFaturamento() {
/* 49 */     return this.faturamento;
/*    */   }
/*    */   
/*    */   public void setFaturamento(BigDecimal faturamento) {
/* 53 */     this.faturamento = faturamento;
/*    */   }
/*    */   
/*    */   public String getTipoRegistro() {
/* 57 */     return this.tipoRegistro;
/*    */   }
/*    */   
/*    */   public void setTipoRegistro(String tipoRegistro) {
/* 61 */     this.tipoRegistro = tipoRegistro;
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\model\ItemPlannera.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
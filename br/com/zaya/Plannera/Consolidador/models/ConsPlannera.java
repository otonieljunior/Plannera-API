/*    */ package br.com.zaya.Plannera.Consolidador.models;
/*    */ 
/*    */ import java.math.BigDecimal;
/*    */ import java.util.Date;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ConsPlannera
/*    */ {
/*    */   private Date dataReferencia;
/*    */   private BigDecimal codEmpresa;
/*    */   private BigDecimal codLocal;
/*    */   private BigDecimal sku;
/*    */   private BigDecimal qtdEstoque;
/*    */   private BigDecimal qtdFaturamento;
/*    */   private String tipoRegistro;
/*    */   private String statusIntegracao;
/*    */   private String mensagemRetorno;
/*    */   private String pontoCd;
/*    */   
/*    */   public String getPontoCd() {
/* 22 */     return this.pontoCd;
/*    */   }
/*    */   
/*    */   public void setPontoCd(String pontoCd) {
/* 26 */     this.pontoCd = pontoCd;
/*    */   }
/*    */   
/*    */   public Date getDataReferencia() {
/* 30 */     return this.dataReferencia;
/*    */   }
/*    */   
/*    */   public void setDataReferencia(Date dataReferencia) {
/* 34 */     this.dataReferencia = dataReferencia;
/*    */   }
/*    */   
/*    */   public BigDecimal getCodEmpresa() {
/* 38 */     return this.codEmpresa;
/*    */   }
/*    */   
/*    */   public void setCodEmpresa(BigDecimal codEmpresa) {
/* 42 */     this.codEmpresa = codEmpresa;
/*    */   }
/*    */   
/*    */   public BigDecimal getCodLocal() {
/* 46 */     return this.codLocal;
/*    */   }
/*    */   
/*    */   public void setCodLocal(BigDecimal codLocal) {
/* 50 */     this.codLocal = codLocal;
/*    */   }
/*    */   
/*    */   public BigDecimal getSku() {
/* 54 */     return this.sku;
/*    */   }
/*    */   
/*    */   public void setSku(BigDecimal sku) {
/* 58 */     this.sku = sku;
/*    */   }
/*    */   
/*    */   public BigDecimal getQtdEstoque() {
/* 62 */     return this.qtdEstoque;
/*    */   }
/*    */   
/*    */   public void setQtdEstoque(BigDecimal qtdEstoque) {
/* 66 */     this.qtdEstoque = qtdEstoque;
/*    */   }
/*    */   
/*    */   public BigDecimal getQtdFaturamento() {
/* 70 */     return this.qtdFaturamento;
/*    */   }
/*    */   
/*    */   public void setQtdFaturamento(BigDecimal qtdFaturamento) {
/* 74 */     this.qtdFaturamento = qtdFaturamento;
/*    */   }
/*    */   
/*    */   public String getTipoRegistro() {
/* 78 */     return this.tipoRegistro;
/*    */   }
/*    */   
/*    */   public void setTipoRegistro(String tipoRegistro) {
/* 82 */     this.tipoRegistro = tipoRegistro;
/*    */   }
/*    */   
/*    */   public String getStatusIntegracao() {
/* 86 */     return this.statusIntegracao;
/*    */   }
/*    */   
/*    */   public void setStatusIntegracao(String statusIntegracao) {
/* 90 */     this.statusIntegracao = statusIntegracao;
/*    */   }
/*    */   
/*    */   public String getMensagemRetorno() {
/* 94 */     return this.mensagemRetorno;
/*    */   }
/*    */   
/*    */   public void setMensagemRetorno(String mensagemRetorno) {
/* 98 */     this.mensagemRetorno = mensagemRetorno;
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\models\ConsPlannera.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
/*     */ package br.com.zaya.Plannera.Consolidador.repository;
/*     */ 
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.core.JapeSession;
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.vo.EntityVO;
/*     */ import br.com.sankhya.jape.wrapper.JapeFactory;
/*     */ import br.com.sankhya.jape.wrapper.JapeWrapper;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import br.com.zaya.Plannera.Consolidador.models.ConsPlannera;
/*     */ import br.com.zaya.Plannera.util.ZayaLogger;
/*     */ import java.sql.Timestamp;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ConsPlanneraRepository
/*     */ {
/*     */   private static final String ENTITY_NAME = "AD_CONSPLANNERA";
/*     */   
/*     */   public void salvar(ConsPlannera cons) throws Exception {
/*  36 */     EntityFacade facade = EntityFacadeFactory.getDWFFacade();
/*  37 */     DynamicVO vo = (DynamicVO)facade.getDefaultValueObjectInstance("AD_CONSPLANNERA");
/*  38 */     vo.setProperty("DATA_REFERENCIA", cons.getDataReferencia());
/*  39 */     vo.setProperty("PONTOCD", cons.getPontoCd());
/*  40 */     vo.setProperty("CODEMP", cons.getCodEmpresa());
/*  41 */     vo.setProperty("CODLOCAL", cons.getCodLocal());
/*  42 */     vo.setProperty("CODPROD", cons.getSku());
/*  43 */     vo.setProperty("QTD_ESTOQUE", cons.getQtdEstoque());
/*  44 */     vo.setProperty("QTD_FATURAMENTO", cons.getQtdFaturamento());
/*  45 */     vo.setProperty("TIPO_REGISTRO", cons.getTipoRegistro());
/*  46 */     vo.setProperty("STATUS_INTEGRACAO", cons.getStatusIntegracao());
/*  47 */     vo.setProperty("MENSAGEM_RETORNO", cons.getMensagemRetorno());
/*  48 */     facade.createEntity("AD_CONSPLANNERA", (EntityVO)vo);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void removerPorData(Timestamp dataRef) throws Exception {
/*  55 */     ZayaLogger.info(ConsPlanneraRepository.class.getSimpleName(), "Entrou no remover data");
/*  56 */     JapeSession.SessionHandle hnd = null;
/*     */     try {
/*  58 */       hnd = JapeSession.open();
/*  59 */       JapeWrapper configDao = JapeFactory.dao("AD_CONSPLANNERA");
/*  60 */       configDao.deleteByCriteria("TRUNC(DATA_REFERENCIA) = TRUNC(?)", new Object[] { dataRef });
/*  61 */       ZayaLogger.info(ConsPlanneraRepository.class.getSimpleName(), "Removeu por Data");
/*     */     }
/*  63 */     catch (Exception e) {
/*  64 */       e.printStackTrace();
/*     */     } finally {
/*     */       
/*  67 */       JapeSession.close(hnd);
/*     */     } 
/*     */   }
/*     */   
/*     */   public void removerSucessoAntigo(int diasRetencao) throws Exception {
/*  72 */     JapeSession.SessionHandle hnd = null;
/*     */     try {
/*  74 */       hnd = JapeSession.open();
/*  75 */       JapeWrapper configDao = JapeFactory.dao("AD_CONSPLANNERA");
/*  76 */       configDao.deleteByCriteria("NVL(STATUS_INTEGRACAO, 'PENDENTE') IN ('S', 'SUCESSO') AND TRUNC(NVL(DT_CRIACAO, DATA_REFERENCIA)) < TRUNC(SYSDATE) - ?", new Object[] {
/*     */             
/*  78 */             Integer.valueOf(diasRetencao)
/*     */           });
/*  80 */       ZayaLogger.info(ConsPlanneraRepository.class.getSimpleName(), "[LIMPEZA] Regra aplicada: STATUS_INTEGRACAO em ('S','SUCESSO') e idade > " + diasRetencao + " dias.");
/*     */     }
/*  82 */     catch (Exception e) {
/*  83 */       e.printStackTrace();
/*  84 */       throw e;
/*     */     } finally {
/*     */       
/*  87 */       JapeSession.close(hnd);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void marcarSucesso() {
/*  93 */     JdbcWrapper jdbc = null;
/*  94 */     NativeSql sql = null;
/*     */     
/*     */     try {
/*  97 */       jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
/*  98 */       jdbc.openSession();
/*     */       
/* 100 */       sql = new NativeSql(jdbc);
/* 101 */       sql.appendSql("UPDATE AD_CONSPLANNERA ");
/* 102 */       sql.appendSql("   SET STATUS_INTEGRACAO = 'SUCESSO' ");
/* 103 */       sql.appendSql("       ,MENSAGEM_RETORNO = MENSAGEM_RETORNO || ' - REGISTRO NAO ATUALIZADO NA INTEGRACAO' ");
/* 104 */       sql.appendSql(" WHERE NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO') ");
/* 105 */       sql.appendSql("   ");
/*     */ 
/*     */       
/* 108 */       boolean executado = sql.executeUpdate();
/* 109 */       ZayaLogger.info(ConsPlanneraRepository.class.getSimpleName(), "[marcarSucesso] Lote | executeUpdate=" + executado);
/* 110 */     } catch (Exception e) {
/* 111 */       ZayaLogger.warning(ConsPlanneraRepository.class.getSimpleName(), "[marcarSucesso] Erro ao salvar sucesso: " + e.getMessage());
/* 112 */       e.printStackTrace();
/* 113 */       throw new RuntimeException(e);
/*     */     } finally {
/* 115 */       NativeSql.releaseResources(sql);
/* 116 */       JdbcWrapper.closeSession(jdbc);
/* 117 */       ZayaLogger.info(ConsPlanneraRepository.class.getSimpleName(), "[marcarSucesso] FIM salvarSucesso()");
/* 118 */       ZayaLogger.separador();
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\repository\ConsPlanneraRepository.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
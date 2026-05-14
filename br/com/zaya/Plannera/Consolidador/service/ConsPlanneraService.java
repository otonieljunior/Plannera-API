/*     */ package br.com.zaya.Plannera.Consolidador.service;
/*     */ 
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import br.com.zaya.Plannera.Consolidador.models.ConsPlannera;
/*     */ import br.com.zaya.Plannera.Consolidador.repository.ConsPlanneraRepository;
/*     */ import br.com.zaya.Plannera.util.ZayaLogger;
/*     */ import java.math.BigDecimal;
/*     */ import java.sql.ResultSet;
/*     */ import java.sql.Timestamp;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Calendar;
/*     */ import java.util.List;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ConsPlanneraService
/*     */ {
/*     */   private static final int DIAS_RETENCAO_SUCESSO = 4;
/*  27 */   private final ConsPlanneraRepository repository = new ConsPlanneraRepository();
/*     */   
/*     */   public void consolidar() throws Exception {
/*  30 */     ArrayList<ConsPlannera> registros = new ArrayList<>();
/*  31 */     JdbcWrapper jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
/*  32 */     jdbc.openSession();
/*     */     try {
/*  34 */       ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[CONSOLIDACAO] Iniciando consolidacao...");
/*     */       
/*  36 */       limparIntegradosAntigos();
/*  37 */       marcarSucessoRegistrosAntigos();
/*  38 */       Calendar cal = Calendar.getInstance();
/*  39 */       cal.add(5, -1);
/*  40 */       Timestamp dataRef = new Timestamp(cal.getTimeInMillis());
/*     */       
/*  42 */       ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[CONSOLIDACAO] DATA REF: " + dataRef);
/*     */       
/*  44 */       limparConsolidacaoAnterior(dataRef);
/*  45 */       registros.addAll(executarConsultaFaturamento(jdbc, "CD_UB", " CAB.CODEMP = 2 ", " ITE.CODLOCALORIG = 200100 "));
/*  46 */       registros.addAll(executarConsultaFaturamento(jdbc, "CD_NE", " CAB.CODEMP = 209 ", " ITE.CODLOCALORIG = 204000 "));
/*  47 */       registros.addAll(executarConsultaFaturamento(jdbc, "CD_EX", " CAB.CODEMP IN (1,2,109,207) ", " ITE.CODLOCALORIG IN (100700,105000) "));
/*     */       
/*  49 */       registros.addAll(executarConsultaEstoque(jdbc, "CD_UB", " EST.CODEMP IN (2) AND EST.CODLOCAL IN (200100) AND EST.TIPO = 'P' AND EST.CODPARC = 0   "));
/*  50 */       registros.addAll(executarConsultaEstoque(jdbc, "CD_NE", " EST.CODEMP IN (209) AND EST.CODLOCAL IN (204000) AND EST.CODPARC = 0 "));
/*  51 */       registros.addAll(executarConsultaEstoque(jdbc, "CD_EX", " EST.CODEMP IN (1,2,109,207) AND EST.CODLOCAL IN (100700,105000) AND EST.CODPARC = 0 "));
/*  52 */       registros.addAll(executarConsultaTransitoAlagoas(jdbc));
/*  53 */       registros.addAll(executarConsultaTransitoExtrema(jdbc));
/*  54 */       registros.addAll(executarConsultaTransitoDallas(jdbc));
/*  55 */       for (ConsPlannera reg : registros) {
/*     */         
/*  57 */         reg.setDataReferencia((reg.getDataReferencia() != null) ? reg.getDataReferencia() : dataRef);
/*  58 */         ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[SAVE] Salvando registro: SKU=" + reg.getSku() + " | Tipo=" + reg.getTipoRegistro() + " | Empresa=" + reg.getCodEmpresa() + " | Local=" + reg.getCodLocal() + " | Ponto=" + reg.getPontoCd() + " | Referencia=" + reg.getDataReferencia());
/*     */         
/*  60 */         this.repository.salvar(reg);
/*     */       } 
/*  62 */       ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[CONSOLIDACAO] Consolidacao concluida. Total registros: " + registros.size());
/*     */     }
/*  64 */     catch (Exception e) {
/*  65 */       ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[ERRO] Erro durante a consolidacao: " + e.getMessage());
/*  66 */       throw e;
/*     */     } finally {
/*     */       
/*  69 */       jdbc.closeSession();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void limparIntegradosAntigos() throws Exception {
/*  74 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "Limpando registros SUCESSO com mais de 4 dias...");
/*  75 */     this.repository.removerSucessoAntigo(4);
/*     */   }
/*     */   
/*     */   private void limparConsolidacaoAnterior(Timestamp dataRef) throws Exception {
/*  79 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "Limpando registros antigos da data: " + dataRef);
/*  80 */     this.repository.removerPorData(dataRef);
/*     */   }
/*     */   
/*     */   private void marcarSucessoRegistrosAntigos() throws Exception {
/*  84 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "Atualizado registros antigos nao impactar na consolidacao atual");
/*  85 */     this.repository.marcarSucesso();
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaFaturamentoInternacional(JdbcWrapper jdbc, String pontoEstoque) throws Exception {
/*  89 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/*  90 */     String sql = " SELECT            VGF.CODPROD       AS SKU,            VGF.CODEMP        AS CODEMP,            ITE.CODLOCALORIG  AS CODLOCAL,            SUM(VGF.QTDEVOLPAD) AS QTD  FROM VPLTFATURAMENTO VGF        LEFT OUTER JOIN PLVGFREGVEN REGV ON VGF.CODCENCUS = REGV.CODCENCUS        JOIN DLTSIDATA DT ON DT.DT = VGF.DTREF        LEFT JOIN PLVGFCAB CAB ON CAB.NUNOTA = VGF.NUNOTA        LEFT JOIN ( SELECT          NUNOTA,          CODPROD,          CODLOCALORIG      FROM TGFITE ) ITE ON ITE.NUNOTA = CAB.NUNOTA AND ITE.CODPROD = VGF.CODPROD  WHERE VGF.DTREF >= TRUNC(SYSDATE, 'MM')          AND VGF.DTREF <  ADD_MONTHS(TRUNC(SYSDATE, 'MM'), 1)          AND VGF.CODTIPOPER IN (3311, 3126, 3219, 3432, 3203)          AND VGF.CODEMP IN (1,2,109,207)          AND ITE.CODLOCALORIG IN (100700,105000) GROUP BY           VGF.CODPROD,            VGF.CODEMP,            ITE.CODLOCALORIG";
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 114 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "Executando consulta FATURAMENTO INTERNACIONAL [" + pontoEstoque + "]");
/*     */     
/* 116 */     NativeSql ns = new NativeSql(jdbc);
/* 117 */     ns.appendSql(sql);
/* 118 */     ResultSet rs = ns.executeQuery();
/* 119 */     int count = 0;
/* 120 */     while (rs.next()) {
/* 121 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 122 */       BigDecimal qtd = rs.getBigDecimal("QTD");
/* 123 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 124 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 125 */       ConsPlannera cons = criarBase(sku, "FATURAMENTO_INTERNACIONAL", pontoEstoque, codEmp, codLocal);
/* 126 */       cons.setQtdFaturamento(qtd);
/* 127 */       cons.setQtdEstoque(null);
/* 128 */       lista.add(cons);
/* 129 */       count++;
/*     */     } 
/* 131 */     rs.close();
/*     */     
/* 133 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "Total registros [" + pontoEstoque + "]: " + count);
/*     */     
/* 135 */     return lista;
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaFaturamento(JdbcWrapper jdbc, String pontoEstoque, String filtroEmpresa, String filtroLocal) throws Exception {
/* 139 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/* 140 */     String sql = "SELECT \t\tITE.CODPROD AS SKU, \t\tCAB.CODEMP AS CODEMP, \t\tITE.CODLOCALORIG  AS CODLOCAL, \t\tSUM(TPO.GOLDEV * ITE.QTDNEG) AS QTD, \t\tCAB.DTNEG AS DATA_NEG  FROM TGFCAB CAB  JOIN TGFITE ITE ON ITE.NUNOTA = CAB.NUNOTA  JOIN TGFTOP TPO ON TPO.CODTIPOPER = CAB.CODTIPOPER AND TPO.DHALTER = CAB.DHTIPOPER  JOIN DLTSIDATA DT ON DT.DT = CAB.DTNEG  LEFT JOIN AD_PLTGFCAB PLTCAB ON PLTCAB.NUNOTA = CAB.NUNOTA  LEFT JOIN AD_TPLTTOPCART CAR ON CAB.CODTIPOPER = CAR.CODTIPOPER  WHERE      (ITE.SEQUENCIA > 0 AND ITE.NUNOTA > 0)      AND (CAR.TIPO IN ('B', 'BC', 'D', 'DB', 'DE', 'V', 'VB', 'VC', 'VE'))      AND CAB.STATUSNOTA = 'L'      AND NVL(PLTCAB.AD_GERFAT, 'N') <> 'S'      AND ((TPO.NFE = 'N' AND CAB.STATUSNFE IN ('A', 'S'))           OR (TPO.NFE = 'T' AND CAB.STATUSNFE = 'NA'))      AND (TPO.ATUALFINTERC != 'N'           OR TPO.ATUALESTTERC = 'N'           OR ITE.TERCEIROS <> 'S')      AND (TPO.GOLSINAL = -1           OR (TPO.GOLSINAL = 0 AND TPO.BONIFICACAO = 'S'))     AND " + filtroEmpresa + "    AND " + filtroLocal + "    AND NOT (CAB.CODEMP = 1 AND CAB.CODPARC = 57)      AND ITE.NUNOTA NOT IN (SELECT NUNOTA FROM TGFCAB_EXC)      AND ITE.NUNOTA NOT IN (SELECT NUNOTA FROM TGFCAN)      AND TRUNC(CASE WHEN TPO.GOLDEV = -1 THEN CAB.DTENTSAI ELSE CAB.DTNEG END) >=  CASE WHEN TO_CHAR(SYSDATE, 'D') = '2' THEN TRUNC(SYSDATE) - 3 ELSE TRUNC(SYSDATE) - 1 END  GROUP BY     ITE.CODPROD,      CAB.CODEMP,      ITE.CODLOCALORIG,      CAB.DTNEG ";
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
/*     */ 
/*     */ 
/*     */     
/* 176 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[FATURAMENTO] Executando consulta FATURAMENTO [" + pontoEstoque + "]");
/* 177 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[FATURAMENTO] Filtro Empresa: " + filtroEmpresa);
/* 178 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[FATURAMENTO] Filtro Local: " + filtroLocal);
/*     */     
/* 180 */     NativeSql ns = new NativeSql(jdbc);
/* 181 */     ns.appendSql(sql);
/* 182 */     ResultSet rs = ns.executeQuery();
/* 183 */     int count = 0;
/* 184 */     while (rs.next()) {
/* 185 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 186 */       BigDecimal qtd = rs.getBigDecimal("QTD");
/* 187 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 188 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 189 */       Timestamp dataRef = rs.getTimestamp("DATA_NEG");
/* 190 */       ConsPlannera cons = criarBase(sku, "FATURAMENTO", pontoEstoque, codEmp, codLocal);
/* 191 */       cons.setQtdFaturamento(qtd);
/* 192 */       cons.setQtdEstoque(null);
/* 193 */       cons.setDataReferencia(dataRef);
/* 194 */       lista.add(cons);
/* 195 */       count++;
/*     */     } 
/* 197 */     rs.close();
/*     */     
/* 199 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[FATURAMENTO] Total registros [" + pontoEstoque + "]: " + count);
/*     */     
/* 201 */     return lista;
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaEstoque(JdbcWrapper jdbc, String pontoEstoque, String filtros) throws Exception {
/* 205 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/* 206 */     String sql = "SELECT EST.CODPROD AS SKU,         SYSDATE AS DATA_REF,         EST.CODEMP,         0 AS CODLOCAL,         SUM(NVL(EST.ESTOQUE, 0) - NVL(EST.RESERVADO, 0) - NVL(EST.WMSBLOQUEADO, 0)) AS POSICAO  FROM TGFEST EST  JOIN TGFLOC LOC ON EST.CODLOCAL = LOC.CODLOCAL  JOIN TSIEMP EMP ON EST.CODEMP = EMP.CODEMP WHERE " + filtros + "GROUP BY EST.CODPROD, EST.CODEMP";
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
/* 217 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[ESTOQUE] Executando consulta ESTOQUE [" + pontoEstoque + "]");
/* 218 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[ESTOQUE] Filtros: " + filtros);
/*     */     
/* 220 */     NativeSql ns = new NativeSql(jdbc);
/* 221 */     ns.appendSql(sql);
/* 222 */     ResultSet rs = ns.executeQuery();
/* 223 */     int count = 0;
/* 224 */     while (rs.next()) {
/* 225 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 226 */       BigDecimal qtd = rs.getBigDecimal("POSICAO");
/* 227 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 228 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 229 */       ConsPlannera cons = criarBase(sku, "ESTOQUE", pontoEstoque, codEmp, codLocal);
/* 230 */       cons.setQtdEstoque(qtd);
/* 231 */       cons.setQtdFaturamento(null);
/* 232 */       lista.add(cons);
/* 233 */       count++;
/*     */     } 
/* 235 */     rs.close();
/*     */     
/* 237 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[ESTOQUE] Total registros [" + pontoEstoque + "]: " + count);
/*     */     
/* 239 */     return lista;
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaTransitoAlagoas(JdbcWrapper jdbc) throws Exception {
/* 243 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/*     */     
/* 245 */     String sql = " SELECT * FROM (  SELECT          CAB.DTNEG + 5 as DATA,         ITE.CODPROD AS SKU,          CAB.CODEMP,          ITE.CODLOCALORIG AS CODLOCAL,          SUM(ITE.QTDNEG) AS QTD   FROM TGFCAB CAB   INNER JOIN TGFITE ITE ON ITE.NUNOTA = CAB.NUNOTA   WHERE CAB.CODTIPOPER = 1408     AND CAB.CODEMP = 2     AND CAB.CODPARC = 39565    AND NOT EXISTS (SELECT 1 FROM TGFCAB ENT                           WHERE ENT.NUMNOTA   = CAB.NUMNOTA                             AND ENT.SERIENOTA = CAB.SERIENOTA                             AND ENT.CODEMP    = 209                             AND ENT.CODPARC   = 57)   GROUP BY CAB.DTNEG, ITE.CODPROD, CAB.CODEMP, ITE.CODLOCALORIG  \tUNION ALL  SELECT          CAB.DTNEG + 7 as DATA,         ITE.CODPROD AS SKU,          CAB.CODEMP,          ITE.CODLOCALORIG AS CODLOCAL,          SUM(ITE.QTDNEG - ITE.QTDENTREGUE) AS QTD   FROM TGFCAB CAB   INNER JOIN TGFITE ITE ON ITE.NUNOTA = CAB.NUNOTA   WHERE CAB.CODTIPOPER = 1410     AND CAB.CODEMP = 2     AND CAB.CODPARC = 39565    AND ITE.PENDENTE = 'S'  GROUP BY CAB.DTNEG, ITE.CODPROD, CAB.CODEMP, ITE.CODLOCALORIG  )  ORDER BY 1 ";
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
/*     */ 
/*     */     
/* 280 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Executando consulta TRANSITO [CD_NE - Alagoas]");
/*     */     
/* 282 */     NativeSql ns = new NativeSql(jdbc);
/* 283 */     ns.appendSql(sql);
/* 284 */     ResultSet rs = ns.executeQuery();
/* 285 */     int count = 0;
/* 286 */     while (rs.next()) {
/* 287 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 288 */       BigDecimal qtd = rs.getBigDecimal("QTD");
/* 289 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 290 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 291 */       Timestamp dataRef = rs.getTimestamp("DATA");
/* 292 */       ConsPlannera cons = criarBase(sku, "TRANSITO", "CD_NE", codEmp, codLocal);
/* 293 */       cons.setQtdEstoque(qtd);
/* 294 */       cons.setQtdFaturamento(null);
/* 295 */       cons.setDataReferencia(dataRef);
/* 296 */       lista.add(cons);
/* 297 */       count++;
/*     */     } 
/* 299 */     rs.close();
/*     */     
/* 301 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Total registros [CD_NE]: " + count);
/*     */     
/* 303 */     return lista;
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaTransitoExtrema(JdbcWrapper jdbc) throws Exception {
/* 307 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/*     */     
/* 309 */     String sql = "SELECT      EST.CODPROD AS SKU,      EST.CODEMP,      EST.CODLOCAL,      SUM(EST.ESTOQUE) AS QTD  FROM TGFEST EST      LEFT JOIN TSIEMP EMP ON EMP.CODEMP = EST.CODEMP      INNER JOIN TGFLOC LOC ON LOC.CODLOCAL = EST.CODLOCAL      INNER JOIN TGFPRO PRO ON PRO.CODPROD = EST.CODPROD  WHERE EST.CODEMP = 109      AND EST.CODLOCAL = 100700  GROUP BY      EST.CODPROD,     EST.CODEMP,      EST.CODLOCAL";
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
/* 325 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Executando consulta TRANSITO [CD_EX - Extrema]");
/*     */     
/* 327 */     NativeSql ns = new NativeSql(jdbc);
/* 328 */     ns.appendSql(sql);
/* 329 */     ResultSet rs = ns.executeQuery();
/*     */     
/* 331 */     int count = 0;
/*     */     
/* 333 */     while (rs.next()) {
/* 334 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 335 */       BigDecimal qtd = rs.getBigDecimal("QTD");
/* 336 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 337 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 338 */       ConsPlannera cons = criarBase(sku, "TRANSITO", "CD_EX", codEmp, codLocal);
/* 339 */       cons.setQtdEstoque(qtd);
/* 340 */       cons.setQtdFaturamento(null);
/* 341 */       lista.add(cons);
/* 342 */       count++;
/*     */     } 
/*     */     
/* 345 */     rs.close();
/* 346 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Total registros [CD_EX]: " + count);
/* 347 */     return lista;
/*     */   }
/*     */   
/*     */   private List<ConsPlannera> executarConsultaTransitoDallas(JdbcWrapper jdbc) throws Exception {
/* 351 */     ArrayList<ConsPlannera> lista = new ArrayList<>();
/*     */     
/* 353 */     String sql = " SELECT      ORD.EXPECTED_RECEIVED_AT  AS DATA ,      ITE.SKU AS SKU,      109 AS CODEMP,       0 AS CODLOCAL,      ITE.QUANTITY AS QTD    FROM AD_PURCHASEORDERS ORD      INNER JOIN AD_PURCHASEORDERSITENS ITE ON ORD.CUSTOM_REFERENCE = ITE.CUSTOM_REFERENCE    WHERE ORD.STATUS <> 'received' ";
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 363 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Executando consulta TRANSITO [CD_3PL - Extrema]");
/*     */     
/* 365 */     NativeSql ns = new NativeSql(jdbc);
/* 366 */     ns.appendSql(sql);
/* 367 */     ResultSet rs = ns.executeQuery();
/* 368 */     int count = 0;
/* 369 */     while (rs.next()) {
/* 370 */       BigDecimal sku = rs.getBigDecimal("SKU");
/* 371 */       BigDecimal qtd = rs.getBigDecimal("QTD");
/* 372 */       BigDecimal codEmp = rs.getBigDecimal("CODEMP");
/* 373 */       BigDecimal codLocal = rs.getBigDecimal("CODLOCAL");
/* 374 */       Timestamp dataRef = rs.getTimestamp("DATA");
/* 375 */       ConsPlannera cons = criarBase(sku, "TRANSITO", "CD_3PL", codEmp, codLocal);
/* 376 */       cons.setQtdEstoque(qtd);
/* 377 */       cons.setQtdFaturamento(null);
/* 378 */       cons.setDataReferencia(dataRef);
/* 379 */       lista.add(cons);
/* 380 */       count++;
/*     */     } 
/* 382 */     rs.close();
/* 383 */     ZayaLogger.info(ConsPlanneraService.class.getSimpleName(), "[TRANSITO] Total registros [CD_3PL]: " + count);
/* 384 */     return lista;
/*     */   }
/*     */   
/*     */   private ConsPlannera criarBase(BigDecimal sku, String tipo, String pontoCd, BigDecimal codEmp, BigDecimal codLocal) {
/* 388 */     ConsPlannera cons = new ConsPlannera();
/* 389 */     cons.setCodEmpresa(codEmp);
/* 390 */     cons.setCodLocal(codLocal);
/* 391 */     cons.setSku(sku);
/* 392 */     cons.setTipoRegistro(tipo);
/* 393 */     cons.setPontoCd(pontoCd);
/* 394 */     cons.setStatusIntegracao("PENDENTE");
/* 395 */     cons.setMensagemRetorno(null);
/* 396 */     return cons;
/*     */   }
/*     */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\Consolidador\service\ConsPlanneraService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
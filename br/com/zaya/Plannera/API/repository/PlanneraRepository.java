/*    */ package br.com.zaya.Plannera.API.repository;
/*    */ 
/*    */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*    */ import br.com.sankhya.jape.sql.NativeSql;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import br.com.zaya.Plannera.API.model.ItemPlannera;
/*    */ import java.sql.ResultSet;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PlanneraRepository
/*    */ {
/*    */   public List<ItemPlannera> buscarItensPendentes() throws Exception {
/* 21 */     System.out.println("=================================================");
/* 22 */     System.out.println("[PlanneraRepository] Iniciando busca de itens pendentes");
/* 23 */     System.out.println("=================================================");
/* 24 */     ArrayList<ItemPlannera> lista = new ArrayList<>();
/* 25 */     JdbcWrapper jdbc = null;
/* 26 */     NativeSql sql = null;
/*    */     try {
/* 28 */       jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
/* 29 */       jdbc.openSession();
/* 30 */       System.out.println("[PlanneraRepository] SessÃ£o JDBC aberta");
/* 31 */       sql = new NativeSql(jdbc);
/* 32 */       String query = "SELECT PONTOCD, TIPO_REGISTRO, CODPROD AS SKU,        QTD_FATURAMENTO AS FATURAMENTO,        QTD_FATURAMENTO AS PEDIDO,        QTD_ESTOQUE     AS MAXIMO FROM AD_CONSPLANNERA WHERE NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO')";
/* 33 */       System.out.println("[PlanneraRepository] SQL executado:");
/* 34 */       System.out.println(query);
/* 35 */       sql.appendSql(query);
/* 36 */       ResultSet rs = sql.executeQuery();
/* 37 */       int contador = 0;
/* 38 */       while (rs.next()) {
/* 39 */         ItemPlannera item = new ItemPlannera();
/* 40 */         String pontoCd = rs.getString("PONTOCD");
/* 41 */         String tipoRegistro = rs.getString("TIPO_REGISTRO");
/* 42 */         String sku = rs.getString("SKU");
/* 43 */         item.setPontoCd(pontoCd);
/* 44 */         item.setTipoRegistro(tipoRegistro);
/* 45 */         item.setSku(sku);
/* 46 */         item.setFaturamento(rs.getBigDecimal("FATURAMENTO"));
/* 47 */         item.setPedido(rs.getBigDecimal("PEDIDO"));
/* 48 */         item.setMaximo(rs.getBigDecimal("MAXIMO"));
/* 49 */         lista.add(item);
/* 50 */         System.out.println("[PlanneraRepository] Item #" + ++contador + " | CD=" + pontoCd + " | Tipo=" + tipoRegistro + " | SKU=" + sku + " | FATURAMENTO=" + rs.getBigDecimal("FATURAMENTO") + " | PEDIDO=" + rs.getBigDecimal("PEDIDO") + " | MAXIMO=" + rs.getBigDecimal("MAXIMO"));
/*    */       } 
/* 52 */       System.out.println("-------------------------------------------------");
/* 53 */       System.out.println("[PlanneraRepository] Total de itens retornados: " + contador);
/* 54 */       System.out.println("-------------------------------------------------");
/*    */     }
/* 56 */     catch (Exception e) {
/*    */       try {
/* 58 */         System.err.println("[PlanneraRepository] ERRO ao buscar itens pendentes");
/* 59 */         e.printStackTrace();
/* 60 */         throw e;
/*    */       }
/* 62 */       catch (Throwable throwable) {
/* 63 */         NativeSql.releaseResources(sql);
/* 64 */         JdbcWrapper.closeSession(jdbc);
/* 65 */         System.out.println("[PlanneraRepository] SessÃ£o JDBC encerrada");
/* 66 */         System.out.println("=================================================");
/* 67 */         throw throwable;
/*    */       } 
/*    */     } 
/* 70 */     NativeSql.releaseResources(sql);
/* 71 */     JdbcWrapper.closeSession(jdbc);
/* 72 */     System.out.println("[PlanneraRepository] SessÃ£o JDBC encerrada");
/* 73 */     System.out.println("=================================================");
/* 74 */     return lista;
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\repository\PlanneraRepository.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
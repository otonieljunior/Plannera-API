/*    */ package br.com.zaya.Plannera.API.service;
/*    */ 
/*    */ import br.com.zaya.Plannera.API.domain.TipoRegistro;
/*    */ import br.com.zaya.Plannera.API.model.ItemPlannera;
/*    */ import br.com.zaya.Plannera.API.repository.PlanneraRepository;
/*    */ import br.com.zaya.Plannera.API.service.webhook.EstoqueWebhook;
/*    */ import br.com.zaya.Plannera.API.service.webhook.FaturamentoWebhook;
/*    */ import br.com.zaya.Plannera.API.service.webhook.PlanneraWebhook;
/*    */ import br.com.zaya.Plannera.API.service.webhook.TransitoWebhook;
/*    */ import br.com.zaya.Plannera.util.ZayaLogger;
/*    */ import java.util.EnumMap;
/*    */ import java.util.List;
/*    */ import java.util.Map;
/*    */ import java.util.stream.Collectors;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class PlanneraService
/*    */ {
/* 20 */   private final PlanneraRepository repository = new PlanneraRepository();
/* 21 */   private final Map<TipoRegistro, PlanneraWebhook> webhooks = new EnumMap<>(TipoRegistro.class);
/*    */   
/*    */   public PlanneraService() {
/* 24 */     this.webhooks.put(TipoRegistro.ESTOQUE, new EstoqueWebhook());
/* 25 */     this.webhooks.put(TipoRegistro.TRANSITO, new TransitoWebhook());
/* 26 */     this.webhooks.put(TipoRegistro.FATURAMENTO, new FaturamentoWebhook());
/* 27 */     this.webhooks.put(TipoRegistro.FATURAMENTO_INTERNACIONAL, new FaturamentoWebhook());
/*    */   }
/*    */   
/*    */   public void enviarPendentesAgrupado() {
/* 31 */     ZayaLogger.info(PlanneraService.class.getSimpleName(), "InÃ­cio do envio de pendentes");
/*    */     
/*    */     try {
/* 34 */       List<ItemPlannera> itens = this.repository.buscarItensPendentes();
/* 35 */       ZayaLogger.separador();
/* 36 */       ZayaLogger.info(PlanneraService.class.getSimpleName(), "Total de itens pendentes: " + itens.size());
/* 37 */       ZayaLogger.separador();
/*    */       
/* 39 */       if (itens.isEmpty()) {
/* 40 */         ZayaLogger.info(PlanneraService.class.getSimpleName(), "Nenhum item pendente encontrado. Encerrando.");
/*    */         return;
/*    */       } 
/* 43 */       Map<TipoRegistro, List<ItemPlannera>> porTipo = (Map<TipoRegistro, List<ItemPlannera>>)itens.stream().collect(Collectors.groupingBy(i -> TipoRegistro.from(i.getTipoRegistro())));
/* 44 */       ZayaLogger.info(PlanneraService.class.getSimpleName(), "Tipos encontrados: " + porTipo.keySet());
/* 45 */       for (Map.Entry<TipoRegistro, List<ItemPlannera>> entry : porTipo.entrySet()) {
/* 46 */         TipoRegistro tipo = entry.getKey();
/* 47 */         List<ItemPlannera> itensDoTipo = entry.getValue();
/*    */         
/* 49 */         ZayaLogger.info(PlanneraService.class.getSimpleName(), "-------------------------------------------------/nProcessando TIPO: " + tipo + "/nQuantidade de itens do tipo " + tipo + ": " + itensDoTipo
/*    */             
/* 51 */             .size());
/*    */         
/* 53 */         PlanneraWebhook webhook = this.webhooks.get(tipo);
/* 54 */         if (webhook == null) {
/* 55 */           ZayaLogger.warning(PlanneraService.class.getSimpleName(), "Nenhum webhook configurado para o tipo: " + tipo);
/*    */           continue;
/*    */         } 
/* 58 */         Map<String, List<ItemPlannera>> porPonto = (Map<String, List<ItemPlannera>>)itensDoTipo.stream().collect(Collectors.groupingBy(ItemPlannera::getPontoCd));
/* 59 */         ZayaLogger.info(PlanneraService.class.getSimpleName(), "Pontos (CDs) para o tipo " + tipo + ": " + porPonto.keySet());
/* 60 */         for (Map.Entry<String, List<ItemPlannera>> p : porPonto.entrySet()) {
/* 61 */           ZayaLogger.info(PlanneraService.class.getSimpleName(), (String)p.getKey() + " | Itens: " + ((List)p.getValue()).size());
/*    */         }
/* 63 */         ZayaLogger.info(PlanneraService.class.getSimpleName(), "Enviando para webhook do tipo: " + tipo);
/* 64 */         webhook.enviar(porPonto, tipo);
/* 65 */         ZayaLogger.info(PlanneraService.class.getSimpleName(), "Envio concluÃ­do para o tipo: " + tipo);
/*    */       } 
/* 67 */       ZayaLogger.separador();
/* 68 */       ZayaLogger.info(PlanneraService.class.getSimpleName(), "Fim do processamento");
/* 69 */       ZayaLogger.separador();
/*    */     }
/* 71 */     catch (Exception e) {
/* 72 */       ZayaLogger.warning(PlanneraService.class.getSimpleName(), "ERRO durante o envio de pendentes: " + e.getMessage());
/* 73 */       e.printStackTrace();
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\service\PlanneraService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
/*     */ package br.com.zaya.Plannera.API.service.http;
/*     */ 
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.wrapper.JapeFactory;
/*     */ import br.com.sankhya.jape.wrapper.JapeWrapper;
/*     */ import br.com.sankhya.jape.wrapper.fluid.FluidUpdateVO;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import br.com.zaya.Plannera.API.domain.TipoRegistro;
/*     */ import br.com.zaya.Plannera.API.model.ItemPlannera;
/*     */ import br.com.zaya.Plannera.util.ZayaLogger;
/*     */ import java.io.BufferedReader;
/*     */ import java.io.InputStream;
/*     */ import java.io.InputStreamReader;
/*     */ import java.io.OutputStream;
/*     */ import java.math.BigDecimal;
/*     */ import java.net.HttpURLConnection;
/*     */ import java.net.URL;
/*     */ import java.nio.charset.StandardCharsets;
/*     */ import java.sql.ResultSet;
/*     */ import java.sql.Timestamp;
/*     */ import java.time.LocalDate;
/*     */ import java.util.Base64;
/*     */ import java.util.Collection;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.UUID;
/*     */ import org.json.JSONArray;
/*     */ import org.json.JSONException;
/*     */ import org.json.JSONObject;
/*     */ 
/*     */ 
/*     */ public class HttpPlanneraClient
/*     */ {
/*  37 */   private static final String WEBHOOK_URL = getConfigValue("plannera.webhook.url", "PLANNERA_WEBHOOK_URL", "https://hub.zaya.it/webhook/plannera");
/*  38 */   private static final String BASIC_USER = getConfigValue("plannera.basic.user", "PLANNERA_BASIC_USER", "token");
/*  39 */   private static final String BASIC_PASS = getConfigValue("plannera.basic.pass", "PLANNERA_BASIC_PASS", "7c9a1f3d5e6b8a2c0d4f7e9b3a6c1d2f8e0b5a9c7d4f3e2a1b8c6d0f9a3b7e5");
/*     */   private static final String USER_AGENT = "Skala-Plannera/1.0";
/*     */   private static final int CONNECT_TIMEOUT_MS = 30000;
/*     */   private static final int READ_TIMEOUT_MS = 60000;
/*     */   private static final String STATUS_SUCESSO = "S";
/*     */   private static final String STATUS_SUCESSO_LEGADO = "SUCESSO";
/*     */   private static final String CRITERIO_PENDENTE_POR_TIPO_E_CD = "NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO') AND TRUNC(NVL(DATA_REFERENCIA, DT_CRIACAO)) = TRUNC(SYSDATE) - 1 AND PONTOCD = ? AND TIPO_REGISTRO = ?";
/*     */   
/*     */   public void enviar(Map<String, List<ItemPlannera>> porPonto, TipoRegistro tipo) throws Exception {
/*  48 */     long ini = System.currentTimeMillis();
/*     */     
/*  50 */     ZayaLogger.separador();
/*  51 */     ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "INICIO enviar()/nTipoRegistro: " + tipo + "\nTotal de CDs (pontos): " + ((porPonto == null) ? 0 : porPonto
/*     */         
/*  53 */         .size()));
/*     */     
/*  55 */     ZayaLogger.separador();
/*     */     
/*  57 */     if (porPonto != null && !porPonto.isEmpty()) {
/*  58 */       boolean isFaturamento = (tipo == TipoRegistro.FATURAMENTO || tipo == TipoRegistro.FATURAMENTO_INTERNACIONAL);
/*     */       
/*  60 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "isFaturamento = " + isFaturamento);
/*     */       
/*  62 */       for (Map.Entry<String, List<ItemPlannera>> entry : porPonto.entrySet()) {
/*  63 */         String pontoCdDb = safeTrim(entry.getKey());
/*  64 */         List<ItemPlannera> itens = entry.getValue();
/*  65 */         String codePlannera = montarCodePlannera(pontoCdDb);
/*  66 */         if (codePlannera == null) {
/*  67 */           ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "CD ignorado (fora da regra): PONTOCD=" + pontoCdDb);
/*     */           continue;
/*     */         } 
/*  70 */         ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "-------------------------------------------------\nMontando CD (DB): " + pontoCdDb + " | code (body): " + codePlannera + "\nQtd itens no CD: " + ((itens == null) ? 0 : itens
/*     */ 
/*     */             
/*  73 */             .size()) + "\n-------------------------------------------------");
/*     */ 
/*     */         
/*  76 */         JSONObject body = montarBodyPorCd(codePlannera, itens, isFaturamento);
/*     */         
/*  78 */         ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "PAYLOAD CD=" + codePlannera + ":\n" + body
/*     */             
/*  80 */             .toString() + "\n-------------------------------------------------");
/*     */ 
/*     */ 
/*     */         
/*  84 */         EnvioResultado resultado = enviarHttp(body, codePlannera, tipo);
/*  85 */         if (resultado.isIntegradoComSucesso()) {
/*  86 */           salvarSucesso(pontoCdDb, tipo, resultado.getMensagemParaBanco()); continue;
/*     */         } 
/*  88 */         salvarRetornoNaoConfirmado(pontoCdDb, tipo, resultado.getMensagemParaBanco());
/*  89 */         ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Integracao nao confirmada para CD(body)=" + codePlannera + " | tipo=" + tipo);
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/*  94 */       long fim = System.currentTimeMillis();
/*  95 */       ZayaLogger.separador();
/*  96 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "FIM enviar() | duracao(ms)=" + (fim - ini));
/*  97 */       ZayaLogger.separador();
/*     */     } else {
/*  99 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Nenhum ponto para enviar. Encerrando.");
/*     */     } 
/*     */   }
/*     */   
/*     */   private JSONObject montarBodyPorCd(String codePlannera, List<ItemPlannera> itens, boolean isFaturamento) throws JSONException {
/* 104 */     JSONArray produtos = new JSONArray();
/* 105 */     if (itens != null) {
/* 106 */       for (ItemPlannera item : itens) {
/* 107 */         String sku = (item == null) ? null : item.getSku();
/* 108 */         if (sku != null && !sku.trim().isEmpty()) {
/* 109 */           JSONObject p = new JSONObject();
/* 110 */           p.put("sku", sku.trim());
/* 111 */           if (isFaturamento) {
/* 112 */             BigDecimal bruto = (item == null) ? null : item.getFaturamento();
/* 113 */             p.put("valor", normalizarNumero(bruto));
/* 114 */             if (bruto != null && bruto.compareTo(BigDecimal.ZERO) < 0) {
/* 115 */               ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "AVISO: Faturamento negativo para SKU=" + sku + " | valor=" + bruto);
/*     */             }
/*     */           } else {
/* 118 */             BigDecimal pedidoBruto = (item == null) ? null : item.getPedido();
/* 119 */             BigDecimal maximoBruto = (item == null) ? null : item.getMaximo();
/* 120 */             p.put("seguranca", 0);
/* 121 */             p.put("pedido", normalizarNumero(pedidoBruto));
/* 122 */             p.put("maximo", normalizarNumero(maximoBruto));
/*     */           } 
/*     */           
/* 125 */           produtos.put(p); continue;
/*     */         } 
/* 127 */         ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "SKU nulo/vazio. Ignorando item. CD=" + ((item != null) ? item.getPontoCd() : "null"));
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/* 132 */     JSONObject ponto = new JSONObject();
/* 133 */     ponto.put("code", codePlannera);
/* 134 */     ponto.put("produtos", produtos);
/* 135 */     JSONArray pontosEstoque = new JSONArray();
/* 136 */     pontosEstoque.put(ponto);
/* 137 */     JSONObject body = new JSONObject();
/* 138 */     if (isFaturamento) {
/* 139 */       body.put("data", LocalDate.now().toString());
/*     */     }
/*     */     
/* 142 */     body.put("pontosEstoque", pontosEstoque);
/* 143 */     return body;
/*     */   }
/*     */   
/*     */   private String montarCodePlannera(String pontoCdDb) {
/* 147 */     if (pontoCdDb != null && !pontoCdDb.isEmpty()) {
/* 148 */       String v = pontoCdDb.trim().toUpperCase();
/* 149 */       if (!"CD_UB".equals(v) && !"CD_NE".equals(v) && !"CD_EX".equals(v) && !"CD_3PL".equals(v)) {
/* 150 */         if ("UB".equals(v))
/* 151 */           return "CD_UB"; 
/* 152 */         if ("NE".equals(v))
/* 153 */           return "CD_NE"; 
/* 154 */         if ("EX".equals(v))
/* 155 */           return "CD_EX"; 
/* 156 */         if ("CDUB".equals(v))
/* 157 */           return "CD_UB"; 
/* 158 */         if ("CDNE".equals(v))
/* 159 */           return "CD_NE"; 
/* 160 */         if ("CDEX".equals(v))
/* 161 */           return "CD_EX"; 
/* 162 */         if ("CD-UB".equals(v))
/* 163 */           return "CD_UB"; 
/* 164 */         if ("CD-NE".equals(v))
/* 165 */           return "CD_NE"; 
/* 166 */         if ("CD-EX".equals(v)) {
/* 167 */           return "CD_EX";
/*     */         }
/* 169 */         ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "Codigo de CD nao reconhecido: " + v);
/* 170 */         return null;
/*     */       } 
/*     */       
/* 173 */       return v;
/*     */     } 
/*     */     
/* 176 */     ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "pontoCdDb � null ou vazio");
/* 177 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private Object normalizarNumero(BigDecimal v) {
/* 182 */     if (v == null) {
/* 183 */       return Integer.valueOf(0);
/*     */     }
/* 185 */     BigDecimal n = v.stripTrailingZeros();
/* 186 */     if (n.scale() < 0) {
/* 187 */       n = n.setScale(0);
/*     */     }
/*     */     
/* 190 */     return n;
/*     */   }
/*     */ 
/*     */   
/*     */   private String safeTrim(String s) {
/* 195 */     return (s == null) ? "" : s.trim();
/*     */   }
/*     */   private EnvioResultado enviarHttp(JSONObject body, String codePlannera, TipoRegistro tipo) throws Exception {
/*     */     EnvioResultado resultado;
/* 199 */     String requestId = UUID.randomUUID().toString();
/*     */     
/* 201 */     ZayaLogger.separador();
/* 202 */     ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "INICIO enviarHttp() | requestId=" + requestId + "\nTipo=" + tipo + " | code(body)=" + codePlannera + "\nEntidade(header)=" + tipo
/*     */         
/* 204 */         .getEntidade() + "\nURL=" + WEBHOOK_URL);
/*     */     
/* 206 */     ZayaLogger.separador();
/*     */     
/* 208 */     HttpURLConnection conn = null;
/*     */ 
/*     */     
/*     */     try {
/* 212 */       URL url = new URL(WEBHOOK_URL);
/* 213 */       conn = (HttpURLConnection)url.openConnection();
/* 214 */       conn.setRequestMethod("POST");
/* 215 */       conn.setDoOutput(true);
/* 216 */       conn.setDoInput(true);
/* 217 */       conn.setUseCaches(false);
/* 218 */       conn.setInstanceFollowRedirects(false);
/* 219 */       conn.setConnectTimeout(30000);
/* 220 */       conn.setReadTimeout(60000);
/* 221 */       String basicAuth = buildBasicAuthHeader();
/*     */       
/* 223 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Basic Auth User: " + BASIC_USER + "\nBasic Auth montado com sucesso (oculto)");
/*     */ 
/*     */       
/* 226 */       conn.setRequestProperty("Authorization", basicAuth);
/* 227 */       conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
/* 228 */       conn.setRequestProperty("Accept", "application/json");
/* 229 */       conn.setRequestProperty("User-Agent", "Skala-Plannera/1.0");
/* 230 */       conn.setRequestProperty("X-Request-Id", requestId);
/* 231 */       String entidade = tipo.getEntidade();
/* 232 */       if (entidade == null || entidade.trim().isEmpty()) {
/* 233 */         ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "tipo.getEntidade() veio vazio/null para tipo=" + tipo);
/*     */       }
/*     */       
/* 236 */       conn.setRequestProperty("Entidade", entidade);
/* 237 */       conn.setRequestProperty("Sub-Entidade", "envia");
/*     */       
/* 239 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Headers configurados:\n  - Authorization: Basic ***\n  - Content-Type: application/json; charset=UTF-8\n  - Accept: application/json\n  - User-Agent: Skala-Plannera/1.0\n  - X-Request-Id: " + requestId + "\n  - Entidade: " + entidade + "\n  - Sub-Entidade: envia");
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 248 */       byte[] payloadBytes = body.toString().getBytes(StandardCharsets.UTF_8);
/* 249 */       conn.setFixedLengthStreamingMode(payloadBytes.length);
/*     */       
/* 251 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Enviando bytes: " + payloadBytes.length);
/*     */       
/* 253 */       OutputStream os = conn.getOutputStream();
/* 254 */       Throwable var11 = null;
/*     */       
/*     */       try {
/* 257 */         os.write(payloadBytes);
/* 258 */         os.flush();
/* 259 */       } catch (Throwable var52) {
/* 260 */         var11 = var52;
/* 261 */         throw var52;
/*     */       } finally {
/* 263 */         if (os != null) {
/* 264 */           if (var11 != null) {
/*     */             try {
/* 266 */               os.close();
/* 267 */             } catch (Throwable var51) {
/* 268 */               var11.addSuppressed(var51);
/*     */             } 
/*     */           } else {
/* 271 */             os.close();
/*     */           } 
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 277 */       int responseCode = conn.getResponseCode();
/* 278 */       String responseMessage = conn.getResponseMessage();
/*     */       
/* 280 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[HTTP] " + tipo + " | code=" + codePlannera + " | HTTP " + responseCode + " " + responseMessage + " | requestId=" + requestId);
/*     */       
/* 282 */       InputStream respStream = (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream();
/* 283 */       String resp = null;
/* 284 */       if (respStream != null) {
/* 285 */         BufferedReader br = new BufferedReader(new InputStreamReader(respStream, StandardCharsets.UTF_8));
/* 286 */         Throwable var14 = null;
/*     */         
/*     */         try {
/* 289 */           StringBuilder sb = new StringBuilder();
/*     */           
/*     */           String line;
/* 292 */           while ((line = br.readLine()) != null) {
/* 293 */             sb.append(line);
/*     */           }
/*     */           
/* 296 */           resp = sb.toString();
/* 297 */           if (responseCode >= 200 && responseCode < 300) {
/* 298 */             ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[HTTP-OK] " + resp);
/*     */           } else {
/* 300 */             ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "[HTTP-ERRO] " + resp);
/* 301 */             if (responseCode == 403) {
/* 302 */               ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "[HTTP-ERRO-403] ACESSO NEGADO! requestId=" + requestId + "\n  - Server: " + conn
/* 303 */                   .getHeaderField("Server") + "\n   - CF-RAY: " + conn
/* 304 */                   .getHeaderField("CF-RAY") + "\n   - WWW-Authenticate: " + conn
/* 305 */                   .getHeaderField("WWW-Authenticate") + "\n   - Verifique se as credenciais Basic Auth estao corretas\n   - Verifique se o token tem permissao para a URL: " + WEBHOOK_URL + "\n   - Verifique se os headers Entidade/Sub-Entidade sao validos\n   - Verifique whitelist de IP/WAF (Cloudflare 1010)\n   - Credenciais usadas: user=" + BASIC_USER);
/*     */             
/*     */             }
/*     */           
/*     */           }
/*     */ 
/*     */         
/*     */         }
/* 313 */         catch (Throwable var54) {
/* 314 */           var14 = var54;
/* 315 */           throw var54;
/*     */         } finally {
/* 317 */           if (br != null) {
/* 318 */             if (var14 != null) {
/*     */               try {
/* 320 */                 br.close();
/* 321 */               } catch (Throwable var50) {
/* 322 */                 var14.addSuppressed(var50);
/*     */               } 
/*     */             } else {
/* 325 */               br.close();
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } else {
/*     */         
/* 331 */         ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "Sem body de resposta (stream nulo).");
/*     */       } 
/*     */       
/* 334 */       boolean confirmado = confirmarIntegracao(responseCode, resp);
/* 335 */       if (!confirmado) {
/* 336 */         ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "API respondeu sem confirmacao explicita de integracao. requestId=" + requestId);
/*     */       }
/* 338 */       resultado = new EnvioResultado(confirmado, responseCode, responseMessage, resp, requestId);
/* 339 */     } catch (Exception e) {
/* 340 */       ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "ERRO enviarHttp(): " + e.getClass().getName() + " | " + e.getMessage());
/* 341 */       e.printStackTrace();
/* 342 */       throw e;
/*     */     } finally {
/* 344 */       if (conn != null) {
/* 345 */         conn.disconnect();
/*     */       }
/*     */       
/* 348 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "FIM enviarHttp() | requestId=" + requestId);
/* 349 */       ZayaLogger.separador();
/*     */     } 
/*     */     
/* 352 */     return resultado;
/*     */   }
/*     */   
/*     */   private boolean confirmarIntegracao(int responseCode, String responseBody) {
/* 356 */     if (responseCode < 200 || responseCode >= 300) {
/* 357 */       return false;
/*     */     }
/* 359 */     if (responseBody == null || responseBody.trim().isEmpty())
/*     */     {
/* 361 */       return true;
/*     */     }
/*     */     
/* 364 */     String bodyTrim = responseBody.trim();
/*     */     try {
/* 366 */       if (bodyTrim.startsWith("{")) {
/* 367 */         JSONObject json = new JSONObject(bodyTrim);
/* 368 */         if (jsonIndicaFalha(json)) {
/* 369 */           return false;
/*     */         }
/* 371 */         if (jsonIndicaSucesso(json)) {
/* 372 */           return true;
/*     */         }
/*     */       } 
/* 375 */       if (bodyTrim.startsWith("[")) {
/* 376 */         JSONArray json = new JSONArray(bodyTrim);
/* 377 */         if (jsonIndicaFalha(json)) {
/* 378 */           return false;
/*     */         }
/* 380 */         if (jsonIndicaSucesso(json)) {
/* 381 */           return true;
/*     */         }
/*     */       } 
/* 384 */     } catch (Exception exception) {}
/*     */ 
/*     */ 
/*     */     
/* 388 */     String lower = bodyTrim.toLowerCase();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 395 */     boolean sucessoTextual = (lower.contains("sucesso") || lower.contains("success") || lower.contains("integrado") || lower.contains("accepted") || lower.contains("processado") || lower.contains("ok") || lower.contains("created"));
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 402 */     boolean falhaTextual = (lower.contains("erro") || lower.contains("error") || lower.contains("falha") || lower.contains("failed") || lower.contains("forbidden") || lower.contains("unauthorized") || lower.contains("rejeitado"));
/*     */     
/* 404 */     if (falhaTextual) {
/* 405 */       return false;
/*     */     }
/*     */     
/* 408 */     return (sucessoTextual || responseCode == 202 || responseCode == 204);
/*     */   }
/*     */   
/*     */   private boolean jsonIndicaSucesso(Object jsonNode) {
/* 412 */     if (jsonNode == null || jsonNode == JSONObject.NULL) {
/* 413 */       return false;
/*     */     }
/*     */     
/* 416 */     if (jsonNode instanceof JSONObject) {
/* 417 */       JSONObject obj = (JSONObject)jsonNode;
/* 418 */       Iterator<?> keys = obj.keys();
/* 419 */       while (keys.hasNext()) {
/* 420 */         String key = String.valueOf(keys.next());
/* 421 */         Object value = obj.opt(key);
/* 422 */         String keyLower = (key == null) ? "" : key.toLowerCase();
/*     */         
/* 424 */         if (("success".equals(keyLower) || "sucesso".equals(keyLower) || "ok".equals(keyLower) || "integrado".equals(keyLower)) && isTruthy(value)) {
/* 425 */           return true;
/*     */         }
/*     */         
/* 428 */         if (("status".equals(keyLower) || "resultado".equals(keyLower) || "message".equals(keyLower) || "mensagem".equals(keyLower) || "detail".equals(keyLower) || "details".equals(keyLower)) && value != null) {
/* 429 */           String texto = String.valueOf(value).toLowerCase();
/* 430 */           if ((texto.contains("sucesso") || texto.contains("success") || texto.contains("integrado") || texto.contains("accepted") || texto.contains("processado") || "ok".equals(texto) || "created".equals(texto)) && 
/* 431 */             !texto.contains("erro") && !texto.contains("error") && !texto.contains("falha") && !texto.contains("failed") && !texto.contains("rejeitado")) {
/* 432 */             return true;
/*     */           }
/*     */         } 
/*     */         
/* 436 */         if ((value instanceof JSONObject || value instanceof JSONArray) && jsonIndicaSucesso(value)) {
/* 437 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 442 */     if (jsonNode instanceof JSONArray) {
/* 443 */       JSONArray arr = (JSONArray)jsonNode;
/* 444 */       for (int i = 0; i < arr.length(); i++) {
/* 445 */         Object value = arr.opt(i);
/* 446 */         if (jsonIndicaSucesso(value)) {
/* 447 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 452 */     return false;
/*     */   }
/*     */   
/*     */   private boolean jsonIndicaFalha(Object jsonNode) {
/* 456 */     if (jsonNode == null || jsonNode == JSONObject.NULL) {
/* 457 */       return false;
/*     */     }
/*     */     
/* 460 */     if (jsonNode instanceof JSONObject) {
/* 461 */       JSONObject obj = (JSONObject)jsonNode;
/* 462 */       Iterator<?> keys = obj.keys();
/* 463 */       while (keys.hasNext()) {
/* 464 */         String key = String.valueOf(keys.next());
/* 465 */         Object value = obj.opt(key);
/* 466 */         String keyLower = (key == null) ? "" : key.toLowerCase();
/*     */         
/* 468 */         if (("success".equals(keyLower) || "sucesso".equals(keyLower) || "ok".equals(keyLower) || "integrado".equals(keyLower)) && isFalsy(value)) {
/* 469 */           return true;
/*     */         }
/*     */         
/* 472 */         if (("error".equals(keyLower) || "erro".equals(keyLower) || "errors".equals(keyLower) || "mensagem".equals(keyLower) || "message".equals(keyLower) || "status".equals(keyLower)) && value != null) {
/* 473 */           String texto = String.valueOf(value).toLowerCase();
/* 474 */           if (texto.contains("erro") || texto.contains("error") || texto.contains("falha") || texto.contains("failed") || texto.contains("forbidden") || texto.contains("unauthorized") || texto.contains("rejeitado")) {
/* 475 */             return true;
/*     */           }
/*     */         } 
/*     */         
/* 479 */         if ((value instanceof JSONObject || value instanceof JSONArray) && jsonIndicaFalha(value)) {
/* 480 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 485 */     if (jsonNode instanceof JSONArray) {
/* 486 */       JSONArray arr = (JSONArray)jsonNode;
/* 487 */       for (int i = 0; i < arr.length(); i++) {
/* 488 */         Object value = arr.opt(i);
/* 489 */         if (jsonIndicaFalha(value)) {
/* 490 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 495 */     return false;
/*     */   }
/*     */   
/*     */   private boolean isTruthy(Object value) {
/* 499 */     if (value == null || value == JSONObject.NULL) {
/* 500 */       return false;
/*     */     }
/* 502 */     if (value instanceof Boolean) {
/* 503 */       return ((Boolean)value).booleanValue();
/*     */     }
/* 505 */     if (value instanceof Number) {
/* 506 */       return (((Number)value).doubleValue() > 0.0D);
/*     */     }
/*     */     
/* 509 */     String txt = String.valueOf(value).trim().toLowerCase();
/* 510 */     return ("true".equals(txt) || "1".equals(txt) || "ok".equals(txt) || "yes".equals(txt) || "sim".equals(txt) || "sucesso".equals(txt) || "success".equals(txt));
/*     */   }
/*     */   
/*     */   private boolean isFalsy(Object value) {
/* 514 */     if (value == null || value == JSONObject.NULL) {
/* 515 */       return false;
/*     */     }
/* 517 */     if (value instanceof Boolean) {
/* 518 */       return !((Boolean)value).booleanValue();
/*     */     }
/* 520 */     if (value instanceof Number) {
/* 521 */       return (((Number)value).doubleValue() == 0.0D);
/*     */     }
/*     */     
/* 524 */     String txt = String.valueOf(value).trim().toLowerCase();
/* 525 */     return ("false".equals(txt) || "0".equals(txt) || "no".equals(txt) || "nao".equals(txt) || "erro".equals(txt) || "error".equals(txt) || "falha".equals(txt) || "failed".equals(txt));
/*     */   }
/*     */   
/*     */   public void salvarSucesso(String pontoCdDb, TipoRegistro tipo) {
/* 529 */     salvarSucesso(pontoCdDb, tipo, "Integracao confirmada pela API");
/*     */   }
/*     */   
/*     */   public void salvarSucesso(String pontoCdDb, TipoRegistro tipo, String mensagemRetorno) {
/* 533 */     ZayaLogger.separador();
/* 534 */     ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "INICIO salvarSucesso()\nPONTOCD(DB)=" + pontoCdDb + " | tipo=" + tipo);
/*     */     
/* 536 */     ZayaLogger.separador();
/*     */     
/* 538 */     JdbcWrapper jdbc = null;
/* 539 */     NativeSql sql = null;
/* 540 */     NativeSql sqlCount = null;
/*     */     
/*     */     try {
/* 543 */       jdbc = EntityFacadeFactory.getDWFFacade().getJdbcWrapper();
/* 544 */       jdbc.openSession();
/*     */       
/* 546 */       sqlCount = new NativeSql(jdbc);
/* 547 */       sqlCount.appendSql("SELECT COUNT(1) AS QTD ");
/* 548 */       sqlCount.appendSql("  FROM AD_CONSPLANNERA ");
/* 549 */       sqlCount.appendSql(" WHERE NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO') ");
/* 550 */       sqlCount.appendSql("   AND TRUNC(NVL(DATA_REFERENCIA, DT_CRIACAO)) >= TRUNC(SYSDATE) - 3 ");
/* 551 */       sqlCount.appendSql("   AND PONTOCD = :PONTOCD ");
/* 552 */       sqlCount.appendSql("   AND TIPO_REGISTRO = :TIPO_REGISTRO");
/* 553 */       sqlCount.setNamedParameter("PONTOCD", pontoCdDb);
/* 554 */       sqlCount.setNamedParameter("TIPO_REGISTRO", tipo.name());
/*     */       
/* 556 */       int candidatos = 0;
/* 557 */       ResultSet rs = sqlCount.executeQuery();
/* 558 */       if (rs.next()) {
/* 559 */         candidatos = rs.getInt("QTD");
/*     */       }
/*     */       
/* 562 */       sql = new NativeSql(jdbc);
/* 563 */       sql.appendSql("UPDATE AD_CONSPLANNERA ");
/* 564 */       sql.appendSql("   SET DT_CRIACAO = :DT_CRIACAO, ");
/* 565 */       sql.appendSql("       STATUS_INTEGRACAO = :STATUS_INTEGRACAO, ");
/* 566 */       sql.appendSql("       MENSAGEM_RETORNO = :MENSAGEM_RETORNO ");
/* 567 */       sql.appendSql(" WHERE NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO') ");
/* 568 */       sql.appendSql("   AND TRUNC(NVL(DATA_REFERENCIA, DT_CRIACAO)) >= TRUNC(SYSDATE) - 3 ");
/* 569 */       sql.appendSql("   AND PONTOCD = :PONTOCD ");
/* 570 */       sql.appendSql("   AND TIPO_REGISTRO = :TIPO_REGISTRO");
/*     */       
/* 572 */       sql.setNamedParameter("DT_CRIACAO", new Timestamp(System.currentTimeMillis()));
/* 573 */       sql.setNamedParameter("STATUS_INTEGRACAO", "S");
/* 574 */       sql.setNamedParameter("MENSAGEM_RETORNO", limitarMensagem(mensagemRetorno));
/* 575 */       sql.setNamedParameter("PONTOCD", pontoCdDb);
/* 576 */       sql.setNamedParameter("TIPO_REGISTRO", tipo.name());
/*     */       
/* 578 */       boolean executado = sql.executeUpdate();
/* 579 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[salvarSucesso] Lote ontem | candidatos=" + candidatos + " | executeUpdate=" + executado);
/* 580 */     } catch (Exception e) {
/* 581 */       ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "[salvarSucesso] Erro ao salvar sucesso: " + e.getMessage());
/* 582 */       e.printStackTrace();
/* 583 */       throw new RuntimeException(e);
/*     */     } finally {
/* 585 */       NativeSql.releaseResources(sqlCount);
/* 586 */       NativeSql.releaseResources(sql);
/* 587 */       JdbcWrapper.closeSession(jdbc);
/* 588 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[HttpPlanneraClient] FIM salvarSucesso()");
/* 589 */       ZayaLogger.separador();
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public void salvarRetornoNaoConfirmado(String pontoCdDb, TipoRegistro tipo, String mensagemRetorno) {
/* 595 */     ZayaLogger.separador();
/* 596 */     ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "INICIO salvarRetornoNaoConfirmado()/nPONTOCD(DB)=" + pontoCdDb + " | tipo=" + tipo);
/*     */     
/* 598 */     ZayaLogger.separador();
/*     */     
/*     */     try {
/* 601 */       JapeWrapper dao = JapeFactory.dao("AD_CONSPLANNERA");
/* 602 */       Collection<DynamicVO> regs = dao.find("NVL(STATUS_INTEGRACAO, 'PENDENTE') NOT IN ('S', 'SUCESSO') AND TRUNC(NVL(DATA_REFERENCIA, DT_CRIACAO)) = TRUNC(SYSDATE) - 1 AND PONTOCD = ? AND TIPO_REGISTRO = ?", new Object[] { pontoCdDb, tipo.name() });
/*     */       
/* 604 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[salvarRetornoNaoConfirmado] Registros encontrados: " + ((regs == null) ? 0 : regs.size()));
/*     */       
/* 606 */       if (regs != null) {
/* 607 */         for (DynamicVO vo : regs) {
/* 608 */           BigDecimal id = vo.asBigDecimal("ID_REGISTRO");
/*     */ 
/*     */           
/* 611 */           FluidUpdateVO up = (FluidUpdateVO)((FluidUpdateVO)dao.prepareToUpdate(vo).set("DT_CRIACAO", new Timestamp(System.currentTimeMillis()))).set("MENSAGEM_RETORNO", limitarMensagem(mensagemRetorno));
/* 612 */           up.update();
/*     */           
/* 614 */           ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "[salvarRetornoNaoConfirmado] Registro " + id + " atualizado com retorno da API.");
/*     */         } 
/*     */       }
/* 617 */     } catch (Exception e) {
/*     */       
/* 619 */       ZayaLogger.warning(HttpPlanneraClient.class.getSimpleName(), "[salvarRetornoNaoConfirmado] Erro ao salvar retorno: " + e.getMessage());
/*     */       
/* 621 */       e.printStackTrace();
/* 622 */       throw new RuntimeException(e);
/*     */     } finally {
/* 624 */       ZayaLogger.info(HttpPlanneraClient.class.getSimpleName(), "FIM salvarRetornoNaoConfirmado()");
/* 625 */       ZayaLogger.separador();
/*     */     } 
/*     */   }
/*     */   
/*     */   private String limitarMensagem(String mensagem) {
/* 630 */     if (mensagem == null) {
/* 631 */       return null;
/*     */     }
/*     */     
/* 634 */     String limpa = mensagem.replace('\n', ' ').replace('\r', ' ').trim();
/* 635 */     if (limpa.length() <= 1000) {
/* 636 */       return limpa;
/*     */     }
/*     */     
/* 639 */     return limpa.substring(0, 1000);
/*     */   }
/*     */   
/*     */   private static String getConfigValue(String propertyKey, String envKey, String fallbackValue) {
/* 643 */     String fromProperty = System.getProperty(propertyKey);
/* 644 */     if (fromProperty != null && !fromProperty.trim().isEmpty()) {
/* 645 */       return fromProperty.trim();
/*     */     }
/* 647 */     String fromEnv = System.getenv(envKey);
/* 648 */     return (fromEnv != null && !fromEnv.trim().isEmpty()) ? fromEnv.trim() : fallbackValue;
/*     */   }
/*     */ 
/*     */   
/*     */   private static String buildBasicAuthHeader() {
/* 653 */     String credentials = BASIC_USER.trim() + ":" + BASIC_PASS.trim();
/* 654 */     return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
/*     */   }
/*     */   
/*     */   private static final class EnvioResultado {
/*     */     private final boolean integradoComSucesso;
/*     */     private final int httpCode;
/*     */     private final String httpMessage;
/*     */     private final String responseBody;
/*     */     private final String requestId;
/*     */     
/*     */     private EnvioResultado(boolean integradoComSucesso, int httpCode, String httpMessage, String responseBody, String requestId) {
/* 665 */       this.integradoComSucesso = integradoComSucesso;
/* 666 */       this.httpCode = httpCode;
/* 667 */       this.httpMessage = httpMessage;
/* 668 */       this.responseBody = responseBody;
/* 669 */       this.requestId = requestId;
/*     */     }
/*     */     
/*     */     public boolean isIntegradoComSucesso() {
/* 673 */       return this.integradoComSucesso;
/*     */     }
/*     */     
/*     */     public String getMensagemParaBanco() {
/* 677 */       String body = (this.responseBody == null || this.responseBody.trim().isEmpty()) ? "(sem body)" : this.responseBody;
/* 678 */       String prefixo = this.integradoComSucesso ? "Integracao confirmada" : "Integracao nao confirmada";
/* 679 */       return prefixo + " | STATUS=" + (this.integradoComSucesso ? "S" : "PENDENTE") + " | STATUS_LEGADO=" + "SUCESSO" + " | HTTP=" + this.httpCode + " " + ((this.httpMessage == null) ? "" : this.httpMessage) + " | requestId=" + this.requestId + " | body=" + body;
/*     */     }
/*     */   }
/*     */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Plannera\API\service\http\HttpPlanneraClient.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
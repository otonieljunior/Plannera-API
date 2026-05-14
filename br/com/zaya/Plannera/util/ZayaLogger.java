/*    */ package br.com.zaya.Plannera.util;
/*    */ 
/*    */ import br.com.sankhya.modelcore.util.SWRepositoryUtils;
/*    */ import java.io.File;
/*    */ import java.io.FileWriter;
/*    */ import java.io.IOException;
/*    */ import java.io.PrintWriter;
/*    */ import java.nio.file.Files;
/*    */ import java.nio.file.Path;
/*    */ import java.nio.file.Paths;
/*    */ import java.nio.file.attribute.FileAttribute;
/*    */ import java.time.LocalDate;
/*    */ import java.time.LocalDateTime;
/*    */ import java.time.format.DateTimeFormatter;
/*    */ 
/*    */ public class ZayaLogger
/*    */ {
/*    */   private static final String LOG_DIR = "logs";
/* 19 */   private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy"); private static final String LOG_PATH = "zy-logs";
/* 20 */   private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
/*    */   
/*    */   public enum Level {
/* 23 */     INFO, WARNING, SEVERE;
/*    */   }
/*    */   
/*    */   public static void info(String classe, String mensagem) {
/* 27 */     gravar(Level.INFO, classe, mensagem, null);
/*    */   }
/*    */   
/*    */   public static void separador() {
/* 31 */     gravar(null, null, "===================================================================================================================================================", null);
/*    */   }
/*    */   
/*    */   public static void warning(String classe, String mensagem) {
/* 35 */     gravar(Level.WARNING, classe, mensagem, null);
/*    */   }
/*    */   
/*    */   public static void severe(String classe, String mensagem, Throwable erro) {
/* 39 */     gravar(Level.SEVERE, classe, mensagem, erro);
/*    */   }
/*    */   
/*    */   private static synchronized void gravar(Level level, String classe, String mensagem, Throwable erro) {
/* 43 */     Path logPath = resolverArquivoLog();
/*    */     
/* 45 */     try (PrintWriter writer = new PrintWriter(new FileWriter(logPath.toFile(), true))) {
/* 46 */       String linha = formatarLinha(level, classe, mensagem);
/* 47 */       writer.println(linha);
/* 48 */     } catch (IOException e) {
/* 49 */       System.err.println("[ZayaLogger] Falha ao gravar log: " + e.getMessage());
/*    */     } 
/*    */   }
/*    */   
/*    */   private static Path resolverArquivoLog() {
/*    */     try {
/* 55 */       File repo = SWRepositoryUtils.getBaseFolder();
/* 56 */       Path dir = Paths.get(repo.toURI()).resolve("zy-logs");
/*    */       
/* 58 */       if (!Files.exists(dir, new java.nio.file.LinkOption[0])) {
/* 59 */         Files.createDirectories(dir, (FileAttribute<?>[])new FileAttribute[0]);
/*    */       }
/*    */       
/* 62 */       String nomeArquivo = "plannera-" + LocalDate.now().format(DATE_FORMAT) + ".log";
/* 63 */       return dir.resolve(nomeArquivo);
/* 64 */     } catch (IOException e) {
/* 65 */       throw new RuntimeException("[ZayaLogger] Nao foi possivel criar diretorio de logs", e);
/*    */     } 
/*    */   }
/*    */   
/*    */   private static String formatarLinha(Level level, String classe, String mensagem) {
/* 70 */     if (level == null) {
/* 71 */       return mensagem;
/*    */     }
/* 73 */     String timestamp = LocalDateTime.now().format(DATETIME_FORMAT);
/* 74 */     return String.format("[%s] [%-7s] [%s] %s", new Object[] { timestamp, level.name(), classe, mensagem });
/*    */   }
/*    */ }


/* Location:              C:\Users\OtonielMoreiradaSilv\Downloads\skala-plannera-v_3.0.0.8.jar!\br\com\zaya\Planner\\util\ZayaLogger.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
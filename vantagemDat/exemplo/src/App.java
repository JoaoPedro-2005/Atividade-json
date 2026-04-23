import java.io.*;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;

public class App {
    private static final String ARQUIVO_BINARIO = "dados.dat";
    private static final String ARQUIVO_TXT = "dados.txt";
    private static final int NUMERO_DE_DOUBLES = 1_000_000;

    public static void main(String[] args) {
        double[] dados = GeradorDeDados.gerarArrayDeDoubles(NUMERO_DE_DOUBLES);

        // Gravação em formato binário (usando NIO para eficiência)
        long tempoInicioBinarioGravacao = System.nanoTime();
        gravarBinarioNIO(dados);
        long tempoFimBinarioGravacao = System.nanoTime();
        long tempoGravacaoBinario = tempoFimBinarioGravacao - tempoInicioBinarioGravacao;
        File arquivoBinario = new File(ARQUIVO_BINARIO);
        long tamanhoBinario = arquivoBinario.length();

        // Gravação em formato texto
        long tempoInicioTextoGravacao = System.nanoTime();
        gravarTexto(dados);
        long tempoFimTextoGravacao = System.nanoTime();
        long tempoGravacaoTexto = tempoFimTextoGravacao - tempoInicioTextoGravacao;
        File arquivoTexto = new File(ARQUIVO_TXT);
        long tamanhoTexto = arquivoTexto.length();

        System.out.println("--- Gravação ---");
        System.out.printf("%-35s %10.3f ms%n", "Tempo de gravação (Binário):", tempoGravacaoBinario / 1_000_000.0);
        System.out.printf("%-35s %10.3f ms%n", "Tempo de gravação (Texto):", tempoGravacaoTexto / 1_000_000.0);
        System.out.printf("%-35s %10d bytes%n", "Tamanho do arquivo (Binário):", tamanhoBinario);
        System.out.printf("%-35s %10d bytes%n", "Tamanho do arquivo (Texto):", tamanhoTexto);

        System.out.println("\n--- Leitura ---");

        // Leitura do formato binário (usando NIO para eficiência)
        long tempoInicioBinarioLeitura = System.nanoTime();
        double[] dadosLidosBinario = lerBinarioNIO();
        long tempoFimBinarioLeitura = System.nanoTime();
        long tempoLeituraBinario = tempoFimBinarioLeitura - tempoInicioBinarioLeitura;

        // Leitura do formato texto
        long tempoInicioTextoLeitura = System.nanoTime();
        double[] dadosLidosTexto = lerTexto();
        long tempoFimTextoLeitura = System.nanoTime();
        long tempoLeituraTexto = tempoFimTextoLeitura - tempoInicioTextoLeitura;

        System.out.println("Tempo de leitura (Binário): " + tempoLeituraBinario / 1_000_000.0 + " ms");
        System.out.println("Tempo de leitura (Texto): " + tempoLeituraTexto / 1_000_000.0 + " ms");

        // Opcional: Verificar se os dados lidos são iguais (para uma pequena amostra)
        System.out.println("\nPrimeiros 10 dados lidos (Binário): " + Arrays.toString(Arrays.copyOf(dadosLidosBinario, 10)));
        System.out.println("Primeiros 10 dados lidos (Texto): " + Arrays.toString(Arrays.copyOf(dadosLidosTexto, 10)));
    }

    public static void gravarBinarioNIO(double[] dados) {
        try (FileOutputStream fos = new FileOutputStream(ARQUIVO_BINARIO);
             FileChannel fc = fos.getChannel()) {
    
            int numBytes = dados.length * Double.BYTES;
            ByteBuffer byteBuffer = ByteBuffer.allocate(numBytes);
    
            // Preenche o ByteBuffer diretamente com os dados
            for (double d : dados) {
                byteBuffer.putDouble(d);
            }
    
            byteBuffer.flip(); // Prepara para escrita no canal
    
            while (byteBuffer.hasRemaining()) {
                fc.write(byteBuffer);
            }
    
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    public static double[] lerBinarioNIO() {
        File file = new File(ARQUIVO_BINARIO);
        double[] dadosLidos = new double[(int) (file.length() / Double.BYTES)];
        try (FileChannel fc = new FileInputStream(file).getChannel()) {
            ByteBuffer byteBuffer = ByteBuffer.allocate((int) file.length());
            fc.read(byteBuffer);
            byteBuffer.flip();
            DoubleBuffer doubleBuffer = byteBuffer.asDoubleBuffer();
            doubleBuffer.get(dadosLidos);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return dadosLidos;
    }

    public static void gravarTexto(double[] dados) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO_TXT))) {
            for (double d : dados) {
                pw.println(d);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static double[] lerTexto() {
        File file = new File(ARQUIVO_TXT);
        double[] dadosLidos = new double[NUMERO_DE_DOUBLES];
        int index = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                try {
                    dadosLidos[index++] = Double.parseDouble(linha);
                } catch (NumberFormatException e) {
                    // Ignorar linhas que não são números (se houver)
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return Arrays.copyOf(dadosLidos, index); // Ajustar o tamanho do array lido
    }
}
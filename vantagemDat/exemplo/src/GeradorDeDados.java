import java.util.Random;

public class GeradorDeDados {
    public static double[] gerarArrayDeDoubles(int tamanho) {
        double[] dados = new double[tamanho];
        Random random = new Random();
        for (int i = 0; i < tamanho; i++) {
            dados[i] = random.nextDouble() * 1000; // Números aleatórios até 1000
        }
        return dados;
    }
}
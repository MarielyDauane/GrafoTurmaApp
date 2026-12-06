import javax.swing.*;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            GrafoModel model = new GrafoModel();

            // Carga inicial de exemplo
            model.adicionarOuAtualizarAluno("Mariely", Arrays.asList("Debora", "Almerindo", "Kailane", "Hugo","João Vitor","Lavinya"));
            model.adicionarOuAtualizarAluno("Debora", Arrays.asList("Mariely", "Almerindo", "Kailane","Hugo","Lavinya"));
            model.adicionarOuAtualizarAluno("Almerindo", Arrays.asList("Mariely", "Debora", "Kailane","Hugo","João Vitor"));
            model.adicionarOuAtualizarAluno("Lavinya", Arrays.asList("Mariely", "Debora","Kailane"));
            model.adicionarOuAtualizarAluno("Hugo", Arrays.asList("Mariely", "Debora", "Kailane","João Vitor","Almerindo"));
            model.adicionarOuAtualizarAluno("Kailane", Arrays.asList("Debora", "Almerindo", "Mariely", "Hugo","João Vitor","Lavinya"));
            model.adicionarOuAtualizarAluno("João Vitor", Arrays.asList("Mariely", "Almerindo","Kailane","Hugo","Almerindo"));

            GrafoView view = new GrafoView(model);
            view.setVisible(true);
        });
    }
}

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

public class GrafoView extends JFrame {

    private final GrafoModel model;
    private final Map<String, Point> posicoes = new HashMap<>();
    private final PainelDesenhoGrafo painelGrafo;
    private final JTextArea areaMetricas;
    private String noArrastado = null;

    public GrafoView(GrafoModel model) {
        this.model = model;

        setTitle("Modelagem de Redes Sociais — Grafo de Seguidos em Comum");
        setSize(1120, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        painelGrafo = new PainelDesenhoGrafo();
        areaMetricas = new JTextArea();

        add(criarCabecalho(), BorderLayout.NORTH);
        add(painelGrafo, BorderLayout.CENTER);
        add(criarPainelLateral(), BorderLayout.EAST);
        add(criarBarraCadastro(), BorderLayout.SOUTH);

        recalcularLayoutCircular();
        atualizarMetricas();
    }

    private JPanel criarCabecalho() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 24, 38));
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel titulo = new JLabel("Grafo de Conexões da Turma (Instagram)");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel subtitulo = new JLabel("Arestas ponderadas pelo número de colegas seguidos em comum • Arraste os nós para organizar");
        subtitulo.setForeground(new Color(180, 180, 200));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);

        JButton btnReorganizar = estilarBotao("Reorganizar Círculo", new Color(52, 73, 94));
        btnReorganizar.addActionListener(e -> {
            recalcularLayoutCircular();
            painelGrafo.repaint();
        });

        JButton btnExportar = estilarBotao("Salvar PNG", new Color(39, 174, 96));
        btnExportar.addActionListener(e -> exportarImagemPNG());

        botoes.add(btnReorganizar);
        botoes.add(btnExportar);

        header.add(textos, BorderLayout.WEST);
        header.add(botoes, BorderLayout.EAST);
        return header;
    }

    private JPanel criarPainelLateral() {
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setPreferredSize(new Dimension(290, 0));
        lateral.setBackground(new Color(30, 30, 47));
        lateral.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel lblTitulo = new JLabel("Métricas e Conexões");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));

        areaMetricas.setEditable(false);
        areaMetricas.setBackground(new Color(22, 22, 34));
        areaMetricas.setForeground(new Color(230, 230, 240));
        areaMetricas.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaMetricas.setLineWrap(true);
        areaMetricas.setWrapStyleWord(true);
        areaMetricas.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(areaMetricas);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 85)));

        lateral.add(lblTitulo, BorderLayout.NORTH);
        lateral.add(scroll, BorderLayout.CENTER);
        return lateral;
    }

    private JPanel criarBarraCadastro() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        barra.setBackground(new Color(24, 24, 38));

        JTextField txtAluno = new JTextField(12);
        JTextField txtSeguidos = new JTextField(26);
        JButton btnSalvar = estilarBotao("Adicionar / Atualizar Aluno", new Color(142, 68, 173));
        JButton btnLimpar = estilarBotao("Limpar Grafo", new Color(192, 57, 43));

        JLabel l1 = new JLabel("Aluno:");
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("Segue na turma (separado por vírgula):");
        l2.setForeground(Color.WHITE);

        btnSalvar.addActionListener(e -> {
            String aluno = txtAluno.getText().trim();
            if (!aluno.isEmpty()) {
                List<String> lista = Arrays.asList(txtSeguidos.getText().split(","));
                model.adicionarOuAtualizarAluno(aluno, lista);
                recalcularLayoutCircular();
                atualizarMetricas();
                painelGrafo.repaint();
                txtAluno.setText("");
                txtSeguidos.setText("");
            }
        });

        btnLimpar.addActionListener(e -> {
            model.limparTudo();
            posicoes.clear();
            atualizarMetricas();
            painelGrafo.repaint();
        });

        barra.add(l1);
        barra.add(txtAluno);
        barra.add(l2);
        barra.add(txtSeguidos);
        barra.add(btnSalvar);
        barra.add(btnLimpar);
        return barra;
    }

    private JButton estilarBotao(String texto, Color corFundo) {
        JButton btn = new JButton(texto);
        btn.setBackground(corFundo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    public final void recalcularLayoutCircular() {
        List<String> alunos = model.getAlunos();
        int total = alunos.size();
        if (total == 0) return;

        int largura = painelGrafo.getWidth() > 0 ? painelGrafo.getWidth() : 780;
        int altura = painelGrafo.getHeight() > 0 ? painelGrafo.getHeight() : 540;
        int centroX = largura / 2;
        int centroY = altura / 2;
        int raio = Math.min(largura, altura) / 2 - 70;

        for (int i = 0; i < total; i++) {
            double angulo = 2 * Math.PI * i / total - (Math.PI / 2);
            int x = (int) (centroX + raio * Math.cos(angulo));
            int y = (int) (centroY + raio * Math.sin(angulo));
            posicoes.put(alunos.get(i), new Point(x, y));
        }
    }

    public final void atualizarMetricas() {
        List<String> alunos = model.getAlunos();
        List<GrafoModel.Aresta> arestas = model.calcularArestasEmComum();

        StringBuilder sb = new StringBuilder();
        sb.append("RESUMO DA REDE\n");
        sb.append("------------------------------\n");
        sb.append("Vértices (Alunos): ").append(alunos.size()).append("\n");
        sb.append("Arestas (Pares)  : ").append(arestas.size()).append("\n");
        sb.append(String.format("Densidade        : %.2f%%\n\n", model.calcularDensidade() * 100));

        sb.append("GRAU POR ALUNO\n");
        sb.append("------------------------------\n");
        for (String aluno : alunos) {
            sb.append(String.format("• %-14s : %d conexões\n", aluno, model.getGrau(aluno)));
        }

        sb.append("\nDETALHE EM COMUM\n");
        sb.append("------------------------------\n");
        for (GrafoModel.Aresta a : arestas) {
            sb.append(a.origem).append(" <-> ").append(a.destino)
                    .append(" (").append(a.getPeso()).append("):\n  ")
                    .append(String.join(", ", a.emComum)).append("\n\n");
        }

        areaMetricas.setText(sb.toString());
        areaMetricas.setCaretPosition(0);
    }

    private void exportarImagemPNG() {
        try {
            BufferedImage img = new BufferedImage(painelGrafo.getWidth(), painelGrafo.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            painelGrafo.paint(g2);
            g2.dispose();

            File arquivo = new File("grafo_turma.png");
            ImageIO.write(img, "png", arquivo);
            JOptionPane.showMessageDialog(this, "Imagem salva em:\n" + arquivo.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar imagem: " + ex.getMessage());
        }
    }

    private class PainelDesenhoGrafo extends JPanel {
        private static final int RAIO_NO = 28;

        public PainelDesenhoGrafo() {
            setBackground(new Color(18, 18, 28));

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    for (Map.Entry<String, Point> entry : posicoes.entrySet()) {
                        if (e.getPoint().distance(entry.getValue()) <= RAIO_NO) {
                            noArrastado = entry.getKey();
                            break;
                        }
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (noArrastado != null) {
                        posicoes.put(noArrastado, e.getPoint());
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    noArrastado = null;
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 1. Desenha arestas e pesos
            for (GrafoModel.Aresta aresta : model.calcularArestasEmComum()) {
                Point p1 = posicoes.get(aresta.origem);
                Point p2 = posicoes.get(aresta.destino);
                if (p1 == null || p2 == null) continue;

                int peso = aresta.getPeso();
                g2.setStroke(new BasicStroke(1.5f + peso * 1.3f));
                g2.setColor(new Color(155, 89, 182, 175));
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                int meioX = (p1.x + p2.x) / 2;
                int meioY = (p1.y + p2.y) / 2;

                g2.setColor(new Color(32, 32, 48));
                g2.fillOval(meioX - 11, meioY - 11, 22, 22);
                g2.setColor(new Color(241, 196, 15));
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString(String.valueOf(peso), meioX - 4, meioY + 5);
            }

            // 2. Desenha vértices
            for (String aluno : model.getAlunos()) {
                Point p = posicoes.get(aluno);
                if (p == null) continue;

                g2.setColor(new Color(142, 68, 173));
                g2.fillOval(p.x - RAIO_NO, p.y - RAIO_NO, RAIO_NO * 2, RAIO_NO * 2);

                g2.setStroke(new BasicStroke(2f));
                g2.setColor(Color.WHITE);
                g2.drawOval(p.x - RAIO_NO, p.y - RAIO_NO, RAIO_NO * 2, RAIO_NO * 2);

                FontMetrics fm = g2.getFontMetrics();
                int larguraTexto = fm.stringWidth(aluno);
                g2.drawString(aluno, p.x - (larguraTexto / 2), p.y + 5);
            }
        }
    }
}

package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public class TelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    public TelaPrincipal() {
        super("Sistema de Seguros");
        montarTela();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Sistema de Seguros",
                "Escolha uma funcionalidade para gerenciar os cadastros do sistema"),
                BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new GridLayout(2, 3, 16, 16));
        conteudo.setBackground(GuiUtils.COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(24, 24, 24, 24));

        conteudo.add(criarCard("Segurado Pessoa",
                "Cadastro de pessoas f\u00EDsicas seguradas, com CPF, renda e endere\u00E7o.",
                "Abrir cadastro", GuiUtils.COR_AZUL, e -> abrirTela(new TelaSeguradoPessoa())));

        conteudo.add(criarCard("Segurado Empresa",
                "Cadastro de pessoas jur\u00EDdicas seguradas, com CNPJ, faturamento e endere\u00E7o.",
                "Abrir cadastro", GuiUtils.COR_AZUL, e -> abrirTela(new TelaSeguradoEmpresa())));

        conteudo.add(criarCard("Ve\u00EDculo",
                "Cadastro de ve\u00EDculos, categoria e respectivo propriet\u00E1rio.",
                "Abrir cadastro", GuiUtils.COR_VERDE, e -> abrirTela(new TelaVeiculo())));

        conteudo.add(criarCard("Ap\u00F3lice",
                "Cadastro de ap\u00F3lices, ve\u00EDculo vinculado e valores do seguro.",
                "Abrir cadastro", GuiUtils.COR_LARANJA, e -> abrirTela(new TelaApolice())));

        conteudo.add(criarCard("Sinistro",
                "Cadastro de sinistros, com ve\u00EDculo, tipo, datas e valor.",
                "Abrir cadastro", GuiUtils.COR_VERMELHO, e -> abrirTela(new TelaSinistro())));

        conteudo.add(criarCard("Sair",
                "Encerrar a aplica\u00E7\u00E3o.",
                "Sair do sistema", GuiUtils.COR_CINZA, e -> System.exit(0)));

        add(conteudo, BorderLayout.CENTER);
    }

    private JPanel criarCard(String titulo, String descricao, String textoBotao, Color cor,
            java.awt.event.ActionListener acao) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD9E2F3)),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitulo.setForeground(GuiUtils.COR_PRIMARIA);

        JLabel lblDescricao = new JLabel("<html><body style='width: 220px'>" + descricao + "</body></html>");
        lblDescricao.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDescricao.setForeground(new Color(0x555555));

        JPanel textos = new JPanel(new BorderLayout(0, 6));
        textos.setOpaque(false);
        textos.add(lblTitulo, BorderLayout.NORTH);
        textos.add(lblDescricao, BorderLayout.CENTER);

        JButton botao = GuiUtils.criarBotao(textoBotao, cor);
        botao.addActionListener(acao);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(botao, BorderLayout.WEST);

        card.add(textos, BorderLayout.CENTER);
        card.add(rodape, BorderLayout.SOUTH);
        return card;
    }

    private void abrirTela(JFrame tela) {
        tela.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Mantem o look and feel padrao.
        }

        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}

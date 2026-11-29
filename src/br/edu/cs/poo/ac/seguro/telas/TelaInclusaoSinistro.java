package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;
import br.edu.cs.poo.ac.seguro.mediators.DadosSinistro;
import br.edu.cs.poo.ac.seguro.mediators.SinistroMediator;
import br.edu.cs.poo.ac.seguro.mediators.VeiculoMediator;

/**
 * Tela de inclusao de sinistro pelo fluxo novo do mediator
 * ({@link SinistroMediator#incluirSinistro(DadosSinistro, LocalDateTime)}).
 * Serve apenas para exercitar as validacoes de apolice vigente e de valor
 * maximo segurado; nao faz parte da entrega da atividade.
 */
public class TelaInclusaoSinistro extends JFrame {
    private static final long serialVersionUID = 1L;

    private final SinistroMediator sinistroMediator = SinistroMediator.getInstancia();
    private final VeiculoMediator veiculoMediator = VeiculoMediator.getInstancia();

    private final JComboBox<Veiculo> comboVeiculo = new JComboBox<>();
    private final JSpinner campoDataHoraSinistro = GuiUtils.criarCampoDataHora();
    private final JTextField campoUsuarioRegistro = GuiUtils.criarCampoTexto(22);
    private final JFormattedTextField campoValorSinistro = GuiUtils.criarCampoDecimal();
    private final JComboBox<TipoSinistro> campoTipo = new JComboBox<>(TipoSinistro.values());

    public TelaInclusaoSinistro() {
        super("Inclus\u00E3o de Sinistro");
        GuiUtils.rendererVeiculo(comboVeiculo);
        GuiUtils.rendererTipoSinistro(campoTipo);

        montarTela();
        carregarVeiculos();
        limparFormulario();
        GuiUtils.configurarTela(this, 980, 660);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Inclus\u00E3o de Sinistro",
                "Informe os dados do sinistro para validar a ap\u00F3lice vigente"),
                BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(GuiUtils.COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(criarGrupoDados());
        formulario.add(criarPainelBotoes());

        conteudo.add(formulario, BorderLayout.NORTH);
        add(conteudo, BorderLayout.CENTER);
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados do sinistro");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Ve\u00EDculo:", comboVeiculo);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Data/hora do sinistro:", campoDataHoraSinistro);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Usu\u00E1rio do registro:", campoUsuarioRegistro);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Valor do sinistro:", campoValorSinistro);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Tipo do sinistro:", campoTipo);
        linha++;

        return grupo;
    }

    private JPanel criarPainelBotoes() {
        JButton btnIncluir = GuiUtils.criarBotao("Incluir", GuiUtils.COR_VERDE);
        JButton btnLimpar = GuiUtils.criarBotao("Limpar", GuiUtils.COR_CINZA);

        btnIncluir.addActionListener(e -> incluir());
        btnLimpar.addActionListener(e -> limparFormulario());

        JPanel painel = GuiUtils.criarPainelBotoes(btnIncluir, btnLimpar);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        return painel;
    }

    private void carregarVeiculos() {
        GuiUtils.preencherComboVeiculos(comboVeiculo, veiculoMediator.listarVeiculos());
    }

    private void incluir() {
        DadosSinistro dados = criarDadosSinistro();
        try {
            String numero = sinistroMediator.incluirSinistro(dados, LocalDateTime.now());
            GuiUtils.info(this, "Sinistro inclu\u00EDdo: " + numero);
            limparFormulario();
        } catch (ExcecaoValidacaoDados excecao) {
            // Mostra todas as mensagens de validacao, uma por linha.
            GuiUtils.erro(this, String.join("\n", excecao.getMensagens()));
        }
    }

    private DadosSinistro criarDadosSinistro() {
        String placa = "";
        Veiculo veiculo = (Veiculo) comboVeiculo.getSelectedItem();
        if (veiculo != null) {
            placa = veiculo.getPlaca();
        }

        int codigoTipo = 0;
        TipoSinistro tipo = (TipoSinistro) campoTipo.getSelectedItem();
        if (tipo != null) {
            codigoTipo = tipo.getCodigo();
        }

        LocalDateTime dataHoraSinistro = GuiUtils.lerDataHora(campoDataHoraSinistro);
        String usuario = GuiUtils.texto(campoUsuarioRegistro);
        double valor = GuiUtils.lerDouble(campoValorSinistro);

        return new DadosSinistro(placa, dataHoraSinistro, usuario, valor, codigoTipo);
    }

    private void limparFormulario() {
        carregarVeiculos();
        // Um pouco no passado para nao esbarrar na validacao de data/hora atual.
        GuiUtils.definirDataHora(campoDataHoraSinistro, LocalDateTime.now().minusHours(1));
        campoUsuarioRegistro.setText("");
        GuiUtils.definirBigDecimal(campoValorSinistro, BigDecimal.ZERO);
        campoTipo.setSelectedIndex(0);
        comboVeiculo.requestFocusInWindow();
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

        SwingUtilities.invokeLater(() -> new TelaInclusaoSinistro().setVisible(true));
    }
}

package br.edu.cs.poo.ac.seguro.telas;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import br.edu.cs.poo.ac.seguro.entidades.Endereco;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoPessoa;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoMediator;
import br.edu.cs.poo.ac.seguro.mediators.SeguradoPessoaMediator;

public class TelaSeguradoPessoa extends JFrame {
    private static final long serialVersionUID = 1L;

    private final SeguradoPessoaMediator seguradoPessoaMediator = SeguradoPessoaMediator.getInstancia();
    private final SeguradoMediator seguradoMediator = SeguradoMediator.getInstancia();

    private final JFormattedTextField campoCpf = GuiUtils.criarCampoMascarado("###.###.###-##");
    private final JTextField campoNome = GuiUtils.criarCampoTexto(32);
    private final JSpinner campoDataNascimento = GuiUtils.criarCampoData();
    private final JFormattedTextField campoRenda = GuiUtils.criarCampoDecimal();
    private final JFormattedTextField campoBonus = GuiUtils.criarCampoDecimal();

    private final JTextField campoLogradouro = GuiUtils.criarCampoTexto(32);
    private final JFormattedTextField campoCep = GuiUtils.criarCampoMascarado("#####-###");
    private final JTextField campoNumero = GuiUtils.criarCampoTexto(10);
    private final JTextField campoComplemento = GuiUtils.criarCampoTexto(22);
    private final JComboBox<String> campoPais = GuiUtils.criarComboPais();
    private final JComboBox<String> campoUf = GuiUtils.criarComboUf();
    private final JTextField campoCidade = GuiUtils.criarCampoTexto(28);

    private final JTable tabela = GuiUtils.criarTabela(
            "CPF", "Nome", "Nascimento", "Cidade/UF", "Renda", "B\u00F4nus");

    public TelaSeguradoPessoa() {
        super("Cadastro de Segurado Pessoa");
        montarTela();
        carregarTabela();
        limparFormulario();
        GuiUtils.configurarTela(this, 1120, 760);
    }

    private void montarTela() {
        setLayout(new BorderLayout());
        add(GuiUtils.criarCabecalho("Segurado Pessoa",
                "Inclus\u00E3o, consulta, altera\u00E7\u00E3o e exclus\u00E3o de segurados pessoa f\u00EDsica"),
                BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout(0, 12));
        conteudo.setBackground(GuiUtils.COR_FUNDO);
        conteudo.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(criarGrupoDados());
        formulario.add(criarGrupoEndereco());
        formulario.add(criarPainelBotoes());

        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(GuiUtils.criarPainelTabela("Segurados pessoa cadastrados", tabela),
                BorderLayout.CENTER);
        add(conteudo, BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    private JPanel criarGrupoDados() {
        JPanel grupo = GuiUtils.criarGrupo("Dados do segurado");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "CPF:", campoCpf);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Nome:", campoNome);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Data de nascimento:", campoDataNascimento);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Renda:", campoRenda);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "B\u00F4nus:", campoBonus);
        return grupo;
    }

    private JPanel criarGrupoEndereco() {
        JPanel grupo = GuiUtils.criarGrupo("Endere\u00E7o");
        int linha = 0;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Logradouro:", campoLogradouro, 3);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "CEP:", campoCep);
        GuiUtils.adicionarCampo(grupo, 2, linha, "N\u00FAmero:", campoNumero);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "Complemento:", campoComplemento);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Pa\u00EDs:", campoPais);
        linha++;

        GuiUtils.adicionarCampo(grupo, 0, linha, "UF:", campoUf);
        GuiUtils.adicionarCampo(grupo, 2, linha, "Cidade:", campoCidade);
        return grupo;
    }

    private JPanel criarPainelBotoes() {
        JButton btnBuscar = GuiUtils.criarBotao("Buscar", GuiUtils.COR_AZUL);
        JButton btnIncluir = GuiUtils.criarBotao("Incluir", GuiUtils.COR_VERDE);
        JButton btnAlterar = GuiUtils.criarBotao("Alterar", GuiUtils.COR_LARANJA);
        JButton btnExcluir = GuiUtils.criarBotao("Excluir", GuiUtils.COR_VERMELHO);
        JButton btnLimpar = GuiUtils.criarBotao("Limpar", GuiUtils.COR_CINZA);

        btnBuscar.addActionListener(e -> buscar());
        btnIncluir.addActionListener(e -> incluir());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparFormulario());

        JPanel painel = GuiUtils.criarPainelBotoes(btnBuscar, btnIncluir, btnAlterar, btnExcluir, btnLimpar);
        painel.setBorder(new EmptyBorder(8, 0, 0, 0));
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        return painel;
    }

    private void carregarTabela() {
        DefaultTableModel modelo = GuiUtils.modelo(tabela);
        modelo.setRowCount(0);

        List<SeguradoPessoa> segurados = seguradoPessoaMediator.listarSeguradosPessoa();
        for (SeguradoPessoa segurado : segurados) {
            String cidadeUf = "";
            if (segurado.getEndereco() != null) {
                cidadeUf = segurado.getEndereco().getCidade() + "/" + segurado.getEndereco().getEstado();
            }
            modelo.addRow(new Object[] {
                GuiUtils.formatarCpf(segurado.getCpf()),
                segurado.getNome(),
                GuiUtils.formatarData(segurado.getDataNascimento()),
                cidadeUf,
                GuiUtils.formatarNumero(segurado.getRenda()),
                GuiUtils.formatarMoeda(segurado.getBonus())
            });
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }

        String cpf = GuiUtils.digitos(String.valueOf(tabela.getValueAt(linha, 0)));
        SeguradoPessoa segurado = seguradoPessoaMediator.buscarSeguradoPessoa(cpf);
        if (segurado != null) {
            preencherFormulario(segurado);
        }
    }

    private void buscar() {
        String cpf = GuiUtils.digitos(campoCpf.getText());
        if (cpf.isEmpty()) {
            GuiUtils.erro(this, "Informe o CPF para realizar a busca.");
            return;
        }

        SeguradoPessoa segurado = seguradoPessoaMediator.buscarSeguradoPessoa(cpf);
        if (segurado == null) {
            GuiUtils.erro(this, "Segurado pessoa n\u00E3o encontrado para o CPF "
                    + GuiUtils.formatarCpf(cpf) + ".");
            return;
        }
        preencherFormulario(segurado);
    }

    private void incluir() {
        SeguradoPessoa segurado = criarSeguradoPessoaDoFormulario();
        if (segurado == null) {
            return;
        }

        String retorno = seguradoPessoaMediator.incluirSeguradoPessoa(segurado);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado pessoa inclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private void alterar() {
        SeguradoPessoa segurado = criarSeguradoPessoaDoFormulario();
        if (segurado == null) {
            return;
        }

        String retorno = seguradoPessoaMediator.alterarSeguradoPessoa(segurado);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado pessoa alterado com sucesso.");
        carregarTabela();
    }

    private void excluir() {
        String cpf = GuiUtils.digitos(campoCpf.getText());
        if (cpf.isEmpty()) {
            GuiUtils.erro(this, "Informe o CPF do segurado que deseja excluir.");
            return;
        }

        if (!GuiUtils.confirmar(this, "Deseja realmente excluir o segurado pessoa de CPF "
                + GuiUtils.formatarCpf(cpf) + "?")) {
            return;
        }

        String retorno = seguradoPessoaMediator.excluirSeguradoPessoa(cpf);
        if (retorno != null) {
            GuiUtils.erro(this, retorno);
            return;
        }

        GuiUtils.info(this, "Segurado pessoa exclu\u00EDdo com sucesso.");
        carregarTabela();
        limparFormulario();
    }

    private SeguradoPessoa criarSeguradoPessoaDoFormulario() {
        String cpf = GuiUtils.digitos(campoCpf.getText());
        String nome = GuiUtils.texto(campoNome);
        Endereco endereco = criarEndereco();
        LocalDate dataNascimento = GuiUtils.lerData(campoDataNascimento);
        BigDecimal renda = GuiUtils.lerBigDecimal(campoRenda);
        BigDecimal bonus = GuiUtils.lerBigDecimal(campoBonus);

        String erro = seguradoMediator.validarNome(nome);
        if (erro == null) {
            erro = seguradoMediator.validarEndereco(endereco);
        }
        if (erro == null) {
            erro = seguradoMediator.validarDataCriacao(dataNascimento);
        }
        if (erro == null) {
            erro = seguradoPessoaMediator.validarCpf(cpf);
        }
        if (erro == null) {
            erro = seguradoPessoaMediator.validarRenda(renda.doubleValue());
        }
        if (erro == null && bonus.compareTo(BigDecimal.ZERO) < 0) {
            erro = "B\u00F4nus n\u00E3o pode ser negativo";
        }

        if (erro != null) {
            GuiUtils.erro(this, erro);
            return null;
        }

        return new SeguradoPessoa(nome, endereco, dataNascimento, bonus, cpf, renda.doubleValue());
    }

    private Endereco criarEndereco() {
        return new Endereco(
                GuiUtils.texto(campoLogradouro),
                GuiUtils.digitos(campoCep.getText()),
                GuiUtils.texto(campoNumero),
                GuiUtils.texto(campoComplemento),
                GuiUtils.lerComboTexto(campoPais),
                (String) campoUf.getSelectedItem(),
                GuiUtils.texto(campoCidade));
    }

    private void preencherFormulario(SeguradoPessoa segurado) {
        campoCpf.setText(GuiUtils.formatarCpf(segurado.getCpf()));
        campoNome.setText(segurado.getNome());
        GuiUtils.definirData(campoDataNascimento, segurado.getDataNascimento());
        GuiUtils.definirDouble(campoRenda, segurado.getRenda());
        GuiUtils.definirBigDecimal(campoBonus, segurado.getBonus());

        Endereco endereco = segurado.getEndereco();
        if (endereco != null) {
            campoLogradouro.setText(endereco.getLogradouro());
            campoCep.setText(GuiUtils.formatarCep(endereco.getCep()));
            campoNumero.setText(endereco.getNumero());
            campoComplemento.setText(endereco.getComplemento());
            campoPais.setSelectedItem(endereco.getPais());
            campoUf.setSelectedItem(endereco.getEstado());
            campoCidade.setText(endereco.getCidade());
        }
    }

    private void limparFormulario() {
        campoCpf.setText("");
        campoNome.setText("");
        GuiUtils.definirData(campoDataNascimento, LocalDate.now().minusYears(30));
        GuiUtils.definirBigDecimal(campoRenda, BigDecimal.ZERO);
        GuiUtils.definirBigDecimal(campoBonus, BigDecimal.ZERO);

        campoLogradouro.setText("");
        campoCep.setText("");
        campoNumero.setText("");
        campoComplemento.setText("");
        campoPais.setSelectedItem("Brasil");
        campoUf.setSelectedItem("PE");
        campoCidade.setText("");

        tabela.clearSelection();
        campoCpf.requestFocusInWindow();
    }
}

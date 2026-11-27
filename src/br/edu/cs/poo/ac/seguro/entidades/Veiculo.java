package br.edu.cs.poo.ac.seguro.entidades;

import java.io.Serializable;
import java.util.concurrent.locks.ReadWriteLock;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Veiculo implements Registro {
    private String placa;
    private int ano;
    private Segurado proprietario;
    private CategoriaVeiculo categoria;

    public Veiculo(String placa, int ano, Segurado proprietario, CategoriaVeiculo categoria) {
        this.placa = placa;
        this.ano = ano;
        this.proprietario = proprietario;
        this.categoria = categoria;
    }
    
    @Deprecated
    public Veiculo(String placa, int ano, SeguradoEmpresa proprietarioEmpresa, SeguradoPessoa proprietarioPessoa, CategoriaVeiculo categoria) {
        this(placa, ano, proprietarioEmpresa != null ? proprietarioEmpresa : proprietarioPessoa, categoria);
    }

    @Override
    public String getIdUnico() {
        return placa;
    }
}

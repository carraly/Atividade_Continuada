package br.edu.cs.poo.ac.seguro.daos;

import java.io.Serializable;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;

public class DAOGenerico {
	protected CadastroObjetos cadastro;

	public Serializable[] buscarTodos() {
		return cadastro.buscarTodos();
	}
}

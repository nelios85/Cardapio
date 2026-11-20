package mx.florinda.cardapio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLDatabase implements Database {

	@Override
	public List<ItemCardapio> listaDeItensCardapio() {

		List<ItemCardapio> itensCardapio = new ArrayList<>();
		List<ItemCardapio> itens = new ArrayList<>();
		String sql = "SELECT id, nome, descricao, categoria, preco, preco_promocional FROM item_cardapio";
		
		try (Connection conn = 
				DriverManager.getConnection("jdbc:mysql://localhost:3306/cardapio", "root", System.getenv("MYSQL_ROOT_PASSWORD"));
		 
		 PreparedStatement ps = conn.prepareStatement(sql);
		 ResultSet rs = ps.executeQuery()){
		 
		while (rs.next()) {
			 long id = rs.getLong("id");
			 String nome = rs.getString("nome");
			 String descricao = rs.getString("descricao");
			 String categoriaStr = rs.getString("categoria");
			 BigDecimal preco = rs.getBigDecimal("preco");
			 BigDecimal precoPromocional = rs.getBigDecimal("preco_promocional");
			 
			 ItemCardapio itemCardapio = new ItemCardapio(id, nome, descricao, 
					 ItemCardapio.CategoriaCardapio.valueOf(categoriaStr), preco, precoPromocional);
			 itensCardapio.add(itemCardapio);
		}
		
			return itens;
		} catch (SQLException e) {
		 throw new RuntimeException(e);
		}
	}

	@Override
	public int totalItensCardapio() {
		
		String sql = "SELECT COUNT(*) FROM item_cardapio";
		try (Connection conn = 
					DriverManager.getConnection("jdbc:mysql://localhost:3306/cardapio", "root", System.getenv("MYSQL_ROOT_PASSWORD"));
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			int total = 0;
			if (rs.next()) {
				total = rs.getInt(1);
			}
			return total;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void adicionaItemCardapio(ItemCardapio item) {

		String sql = "INSERT INTO item_cardapio (id, nome, descricao, categoria, preco, preco_promocional) VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cardapio", "root", System.getenv("MYSQL_ROOT_PASSWORD"));
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, item.id());
			ps.setString(2, item.nome());
			ps.setString(3, item.descricao());
			ps.setString(4, item.categoria().name());
			ps.setBigDecimal(5, item.preco());
			ps.setBigDecimal(6, item.precoComDesconto());
			ps.execute();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public Optional<ItemCardapio> itemCardapioPorId(long id) {
		throw new UnsupportedOperationException("TODO");
	}

	@Override
	public boolean removerItemCardapio(Long idParaRemover) {
		throw new UnsupportedOperationException("TODO");
	}

	@Override
	public boolean alterarPrecoItemCardapio(long itemId, BigDecimal novoPreco) {
		throw new UnsupportedOperationException("TODO");
	}

}

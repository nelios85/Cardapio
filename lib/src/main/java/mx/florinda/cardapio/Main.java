package mx.florinda.cardapio;

import java.math.BigDecimal;

import com.google.gson.Gson;

import mx.florinda.cardapio.ItemCardapio.CategoriaCardapio;

public class Main {
	public static void main(String[] args) {
		ItemCardapio refrescoDoChaves = new ItemCardapio(1L, "Refresco do Chaves", """
				Suco de limão que parece tamarino e tem gosto de groselha
				""", CategoriaCardapio.BEBIDAS, new BigDecimal("2.99"), null );
		
		Gson gson = new Gson();
		String json = gson.toJson(refrescoDoChaves);
		System.out.println(json);
	}
}

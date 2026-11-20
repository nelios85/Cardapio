package mx.florinda.cardapio;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.gson.Gson;

public class ServidorItensCardapioComSocket {

	private static final Database database = new InMemoryDatabase();

	public static void main(String[] args) throws Exception {

		// limitando o numero de threads para 50
		// usando no prompt o comando jconsole para monitorar as threads
		// usando apache jmetter para simular diversos acessos ao servidor
		try (ExecutorService executorService = Executors.newFixedThreadPool(50)) {
			try (ServerSocket serverSocket = new ServerSocket(8099)) {
				System.out.println("Servidor de itens do cardapio rodando na porta 8099...");

				while (true) {
					Socket clientSocket = serverSocket.accept();
					executorService.execute(() -> trataRequisicao(clientSocket));

				}
			}
		}
	}

	private static void trataRequisicao(Socket clientSocket) {
		try (clientSocket) {
			InputStream clientIS = clientSocket.getInputStream();
			StringBuilder requestBuilder = new StringBuilder();
			int data;
			do {
				data = clientIS.read();
				requestBuilder.append((char) data);
			} while (clientIS.available() > 0);

			String request = requestBuilder.toString();
			System.out.println(request); // out é um PrintStream
			System.out.println("\n\nChegou um novo request");

			Thread.sleep(250);

			String[] requestChunks = request.split("\r\n\r\n");
			String requestLineAndHeaders = requestChunks[0];
			String[] requestLineAndHeadersChunks = requestLineAndHeaders.split("\r\n\r\n");
			// String requestLine = requestLineAndHeadersChunks[0];
			String requestLine = requestLineAndHeaders.split("\r\n", 2)[0];
			// String[] requestLineChunks = requestLine.split("");
			String[] requestLineChunks = requestLine.split(" ", 3);

			String method = requestLineChunks[0];
			String requestURI = requestLineChunks[1];

			System.out.println("---------------------------------------------------------");
			System.out.println(method);
			System.out.println(requestURI);

			OutputStream clientOS = clientSocket.getOutputStream();
			PrintStream clientOut = new PrintStream(clientOS);

			if (method.equals("GET") && requestURI.equals("/itensCardapio.json")) {
				System.out.println("Chamou arquivo JSON");
				Path path = Path.of("itensCardapio.json");
				String json = Files.readString(path);

				clientOut.println("HTTP/1.1 200 OK");
				clientOut.println("Content-Type: application/json; charset=UTF-8");
				clientOut.println();
				clientOut.println(json);
			} else if (method.equals("GET") && requestURI.equals("/itens-cardapio/total")) {
				System.out.println("Chamou total de itens de cardápio");
				List<ItemCardapio> listaItensCardapio = database.listaDeItensCardapio();
				int total = listaItensCardapio.size();

				clientOut.println("HTTP/1.1 200 OK");
				clientOut.println("Content-Type: application/json; charset=UTF-8");
				clientOut.println();
				clientOut.println(total);
			} else if (method.equals("POST") && requestURI.equals("/itens-cardapio")) {
				System.out.println("Chamou adição de item cardápio");

				if (requestChunks.length == 1) {
					clientOut.println("HTTP/1.1 400 Bad Request");
					clientOut.println();
					return;
				}

				String body = requestChunks[1];

				Gson gson = new Gson();
				ItemCardapio novoItemCardapio = gson.fromJson(body, ItemCardapio.class);

				System.out.println(novoItemCardapio);

				database.adicionaItemCardapio(novoItemCardapio);

				clientOut.println("HTTP/1.1 201 Created");
				clientOut.println();
			} else {
				System.out.println("URI não encontrada: " + requestURI);

				clientOut.println("HTTP/1.1 404 Not Found");
				clientOut.println();
			}

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}

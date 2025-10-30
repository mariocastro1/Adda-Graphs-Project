package funciones;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;
import org.jgrapht.alg.tour.HeldKarpTSP;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import org.jgrapht.graph.GraphWalk;
import org.jgrapht.graph.SimpleWeightedGraph;


import us.lsi.colors.GraphColors;
import us.lsi.colors.GraphColors.Color;

import us.lsi.graphs.Graphs2;
import us.lsi.graphs.GraphsReader;

public class Ejercicio2 {

	
	// Creacion de clases del grafo
	
	public record Atraccion(String nombre, Integer tiempoDeEsperaMedio, Double popularidad, Integer duracion) {

		// Creamos excepciciones en caso de que alguno de los datos no sean válidos
		public Atraccion {
			if (tiempoDeEsperaMedio < 0) {
				throw new IllegalArgumentException(
						"El tiempo de espera medio de la atracción tiene que ser >= 0");
			}
			if (popularidad < 0. || popularidad > 10.) {
				throw new IllegalArgumentException(
						"La popularidad de la atracción debe ser un número real entre 0. y 10.");
			}
			if (duracion <= 0) {
				throw new IllegalArgumentException("La duración de la atracción debe ser un entero positivo.");
			}
		}

		public static Atraccion of(String nombre, Integer tiempoDeEsperaMedio, Double popularidad, Integer duracion) {
			return new Atraccion(nombre, tiempoDeEsperaMedio, popularidad, duracion);
		}

		/*
		 * con offormat conseguimos que de cada linea del fichero de entrada,
		 *  a través de un split, ésta se al,almacene en un objeto
		 */
		public static Atraccion ofFormat(String[] linea) {
			String nombre = linea[0];
			Integer tiempoDeEsperaMedio = Integer.parseInt(linea[1]);
			Double popularidad = Double.parseDouble(linea[2]);
			Integer duracion = Integer.parseInt(linea[3]);
			return new Atraccion(nombre, tiempoDeEsperaMedio, popularidad, duracion);
		}
	}

	public record Vecindad(Integer id, Double distancia, Double tiempo) {

		private static Integer num = 0;

		public Vecindad {
			if (distancia < 0.) {
				throw new IllegalArgumentException("La distancia debe ser un númerp positivo.");
			}
			if (tiempo < 0.) {
				throw new IllegalArgumentException("El tiempo debe ser un número positivo.");
			}
		}

		public static Vecindad of(Double distancia, Double tiempo) {
			Integer id = num;
			num++;
			return new Vecindad(id, distancia, tiempo);
		}

		public static Vecindad ofFormat(String[] linea) {
			Double distancia = Double.parseDouble(linea[2]);
			Double tiempo = Double.parseDouble(linea[3]);
			Integer id = num;
			num++;
			return new Vecindad(id, distancia, tiempo);
		}

		@Override
		public String toString() {
			return "(distancia: " + this.distancia + ", tiempo: " + this.tiempo + ")";
		}
	}
	
	
	// Creacion del grafo

	public static SimpleWeightedGraph<Atraccion, Vecindad> Grafo_of(String ficheroLectura, String ficheroGuardar) {
		SimpleWeightedGraph<Atraccion, Vecindad> grafo = 
				GraphsReader.newGraph(ficheroLectura,
						linea -> Atraccion.ofFormat((String[]) linea),
						linea -> Vecindad.ofFormat((String[]) linea),
						Graphs2::<Atraccion, Vecindad>simpleWeightedGraph,
						Vecindad::distancia);
		
		// Colorear el grafo original con el camino filtrado
		GraphColors.toDot(grafo, 
				ficheroGuardar,
				v -> v.nombre(),
				a -> String.valueOf(a)
				);
				
				
			return grafo;
	}
	
	
	// Apartados de Ejercicio 2
	
	// Apartado A
	// funcion auxiliar para buscar vertices segun criterios
	public static <V, E, F> V buscaVertices(Graph<V, E> grafo, Function<V, F> filtro, F criterio) {
		return grafo.vertexSet().stream().filter(v -> filtro.apply(v).equals(criterio)).findFirst().get();
	}
	
	// Crear el algortimo de búsqueda del camino más corto, en este caso Dijkstra
	public static GraphPath<Atraccion, Vecindad> apartadoA(SimpleWeightedGraph<Atraccion, Vecindad> grafo, String atraccion1, String atraccion2) {
		var alg = new DijkstraShortestPath<>(grafo);
		Atraccion origen = buscaVertices(grafo, Atraccion::nombre, atraccion1);
		Atraccion destino = buscaVertices(grafo, Atraccion::nombre, atraccion2);
		GraphPath<Atraccion, Vecindad> grafoFiltrado = alg.getPath(origen, destino);
		return grafoFiltrado;
	}
	
	// con esta funcion dibujamos el resultado
	private static void dibapartadoA(SimpleWeightedGraph<Atraccion, Vecindad> grafo, String fichero_salida, GraphPath<Atraccion, Vecindad> grafoFiltrado){
		GraphColors.toDot(
				grafo, 
				fichero_salida,
				v -> ((Atraccion) v).nombre(), arista -> ((Vecindad) arista).toString(),
				a -> GraphColors.colorIf(Color.magenta, grafoFiltrado.getVertexList().contains(a)),
				v -> GraphColors.colorIf(Color.magenta, grafoFiltrado.getEdgeList().contains(v)));
	}


	// APARTADO B
	// para este apartado usaremos HeldKarpTSP para facilitar la busqueda de una forma optima
	public static GraphPath<Atraccion, Vecindad> apartadoB(SimpleWeightedGraph<Atraccion, Vecindad> grafo) {
		GraphPath<Atraccion, Vecindad> circuito = new HeldKarpTSP<Atraccion, Vecindad>().getTour(grafo);
		return circuito;

	}
	
	public static void dibapartadoB(SimpleWeightedGraph<Atraccion, Vecindad> grafo, String fichero_salida, GraphPath<Atraccion, Vecindad> circuito) {
		GraphColors.toDot(
				grafo, 
				fichero_salida,
				v -> ((Atraccion) v).nombre(), arista -> ((Vecindad) arista).toString(), atraccion -> {
					if (circuito.getVertexList().indexOf(atraccion) == 0)
						return GraphColors.color(Color.magenta);
					else
						return GraphColors.colorIf(Color.blue, circuito.getVertexList().contains(atraccion));
				}, 
				v -> GraphColors.colorIf(Color.blue, circuito.getEdgeList().contains(v)));
		
	}


	
	// APARTADO C

	public static GraphWalk<Atraccion, Vecindad> apartadoC(SimpleWeightedGraph<Atraccion, Vecindad> grafo, Integer horas) {
		Double tiempoTranscurrido = 0.;
		Atraccion atraccionActual = grafo.vertexSet().stream().max(Comparator.comparingDouble(Atraccion::popularidad)).orElse(null);
		
		List<Atraccion> camino = new ArrayList<Atraccion>();
		tiempoTranscurrido += atraccionActual.tiempoDeEsperaMedio() + atraccionActual.duracion();
		while (tiempoTranscurrido < horas * 60.) {
			camino.add(atraccionActual);
			Set<Vecindad> vecindades = grafo.edgesOf(atraccionActual);
			Set<Atraccion> atraccionesVecinas = new HashSet<Atraccion>();
			for (Vecindad vecindad : vecindades) {
				atraccionesVecinas.add(grafo.getEdgeSource(vecindad));
				atraccionesVecinas.add(grafo.getEdgeTarget(vecindad));
				atraccionesVecinas.removeAll(camino);
			}
			if (atraccionesVecinas.isEmpty()) { 
				break;
			}
			Atraccion copia = atraccionActual; 
			atraccionActual = atraccionesVecinas.stream()
					.max(Comparator.comparingDouble(Atraccion::popularidad)).orElse(null);
			tiempoTranscurrido += atraccionActual.tiempoDeEsperaMedio() 
					+ atraccionActual.duracion()
					+ grafo.getEdge(copia, atraccionActual).tiempo();

		}
		return new GraphWalk<Atraccion, Vecindad>(grafo, camino, 0.);
	}
	
	public static void dibapartadoC(SimpleWeightedGraph<Atraccion, Vecindad> grafo, String fichero_salida, GraphPath<Atraccion, Vecindad> grafoFiltrado) {
		GraphColors.toDot(grafo,
				fichero_salida,
				vertice -> ((Atraccion) vertice).nombre(), arista -> ((Vecindad) arista).toString(), atraccion -> {
					if (grafoFiltrado.getVertexList().indexOf(atraccion) == 0)
						return GraphColors.color(Color.magenta);
					else
						return GraphColors.colorIf(Color.blue, grafoFiltrado.getVertexList().contains(atraccion));
				}, vecindad -> GraphColors.colorIf(Color.blue, grafoFiltrado.getEdgeList().contains(vecindad)));
	}
	
	
	
	// Pruebas y tests

	public static void main(String[] args) {

		// variables para pruebas
		String fichero_entrada = "src/ficheros/ejercicio2_1.txt";
		String carpeta_salida_inicial = "src/resultados/ej2_inicial.txt";
		String carpeta_salida_A = "src/resultados/ej2_A.txt";
		String carpeta_salida_B = "src/resultados/ej2_B.txt";
		String carpeta_salida_C = "src/resultados/ej2_C.txt";
		
		SimpleWeightedGraph<Atraccion, Vecindad> grafo = Grafo_of(fichero_entrada, carpeta_salida_inicial);
		// tests
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de creacion de grafo");
		System.out.println(grafo);
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado A");
		System.out.println(apartadoA(grafo,"Coches de choque","Raton Vacilon")); // resultados en lista
		dibapartadoA(grafo, carpeta_salida_A, apartadoA(grafo,"Coches de choque","Raton Vacilon"));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado B");
		System.out.println(apartadoB(grafo)); // resultados en lista
		dibapartadoB(grafo, carpeta_salida_B, apartadoB(grafo)); // resultados en el txt
		
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado C");
		System.out.println(apartadoC(grafo, 5)); // resultados en Lista
		dibapartadoC(grafo, carpeta_salida_C, apartadoC(grafo, 5));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");

		
		// Probar resultados en http://www.webgraphviz.com/
	}
	
	
	
	
	
	
	
	
}

package unoeste.fipp.filmesweb.restcontrollers;


import jakarta.servlet.http.HttpServletRequest;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import unoeste.fipp.filmesweb.entities.Erro;
import unoeste.fipp.filmesweb.entities.Genero;
import unoeste.fipp.filmesweb.entities.Movie;
import unoeste.fipp.filmesweb.repositories.MovieRepository;

import java.io.File;
import java.util.ArrayList;
import java.util.List;



@RestController
@RequestMapping("apis")
public class MovieRestController {
    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private HttpServletRequest request;


    @GetMapping("test")
    public ResponseEntity<Object> teste(){
        return ResponseEntity.ok().build();
    }

    @GetMapping("random-movie")
    public ResponseEntity<Object> getRandomMovie(){
        Movie aleatorio;
        List<Movie> movies = movieRepository.getMovies();

        aleatorio = movies.get((int) (Math.random()*movies.size()));
        return ResponseEntity.ok().body(aleatorio);
    }

    @GetMapping("get-movies")
    public ResponseEntity<Object> getAllMovies(){
        List<Movie> movies = movieRepository.getMovies();
        return ResponseEntity.ok().body(movies);
    }

    @GetMapping("get-movie")
    public ResponseEntity<Object> getMovie(String nome){ //Titulo tem que estar ?nome={titulo} (query)
        List<Movie> movies = movieRepository.getMovies();
        for(Movie movie : movies){
            if(movie.getTitulo().equalsIgnoreCase(nome)){
                return ResponseEntity.ok().body(movie);
            }
        }
        return ResponseEntity.badRequest().body(new Erro("Titulo não Existe", ""));
    }

    @GetMapping("get-movies-filter")
    public ResponseEntity<Object> getMovieByFilter(String filter){ //Titulo tem que estar ?nome={titulo} (query)
        List<Movie> movieList = new ArrayList<>();
        for(Movie movie : movieRepository.getMovies()){
            if(movie.getTitulo().toUpperCase().contains(filter.toUpperCase())){
                movieList.add(movie);
            }
        }
        if(!movieList.isEmpty()){
            return ResponseEntity.ok().body(movieList);
        }
        return ResponseEntity.badRequest().body(new Erro("Titulo não Existe", ""));
    }

    @GetMapping("get-movie/{nome}")
    public ResponseEntity<Object> getMovieP(@PathVariable String nome){
        List<Movie> movies = movieRepository.getMovies();
        for(Movie movie : movies){
            if(movie.getTitulo().equals(nome)){
                return ResponseEntity.ok().body(movie);
            }
        }
        return ResponseEntity.badRequest().body(new Erro("Titulo não Existe", ""));
    }

    @PostMapping("add-movie")
    public ResponseEntity<Object> addMovies(@RequestBody Movie novo){
        if(novo.getTitulo() == null || novo.getTitulo().isEmpty()){
            return ResponseEntity.badRequest().body(new Erro("Informações Incompletos", ""));
        }
        movieRepository.addMovie(novo);
        return ResponseEntity.ok().body(novo);
    }

    @PostMapping("add-movie-poster")
    public ResponseEntity<Object> addMoviesPoster(String titulo, String ano, String genero, MultipartFile poster){
        final String UPLOAD_FOLDER = "src/main/resources/static/uploads/";
        if(titulo == null || titulo.isEmpty()){
            System.out.println("titulo");
            System.out.println(titulo);
            return ResponseEntity.badRequest().body(new Erro("Informações Incompletos", ""));
        }
        else{
            Movie novo = new Movie(titulo, ano, genero);
            if(poster != null) {
                String fileName = poster.getOriginalFilename();
                String thumbName = "thumb_" + fileName;
                try{

                    File outputFile = new File(UPLOAD_FOLDER + thumbName);
                    File uploadFolder = new File(UPLOAD_FOLDER);
                    if(!uploadFolder.exists()) uploadFolder.mkdir();
                    Thumbnails.of(poster.getInputStream())
                            .size(200, 200)
                            .toFile(outputFile);
                    poster.transferTo(new File(uploadFolder.getAbsolutePath() + "\\" + fileName));
                    System.out.println(thumbName);
                    System.out.println(uploadFolder.getAbsolutePath() + "\\" + fileName);
                }catch(Exception e){
                    System.out.println(e.getMessage());
                }
            novo.setPoster(fileName);
            }
            movieRepository.addMovie(novo);
            return ResponseEntity.ok().body(novo);
        }
    }

    @GetMapping("list-genre/{genero}")
    public ResponseEntity<Object> listGenero(@PathVariable String genero){
        List<Movie> movies = movieRepository.getMovies();
        List<Movie> gen = new ArrayList<>();
        for(Movie movie : movies){
            if (movie.getCategoria().equalsIgnoreCase(genero)){
                gen.add(movie);
            }
        }
        if(gen.isEmpty()){
            return ResponseEntity.badRequest().body(new Erro("Não encontrado esse Genero", ""));
        }
        else
            return ResponseEntity.ok().body(gen);
    }

    @GetMapping("list-year/{min}/{max}")
    public ResponseEntity<Object> listYear(@PathVariable Integer min, @PathVariable Integer max){
        List<Movie> movies = movieRepository.getMovies();
        List<Movie> year = new ArrayList<>();
        for(Movie movie : movies){
            if (Integer.parseInt(movie.getAno()) >= min && Integer.parseInt(movie.getAno()) <= max)
                year.add(movie);
        }
        if(year.isEmpty())
            return ResponseEntity.badRequest().body(new Erro("Nenhum Filme Encontrado", "Não foi encontrado nenhum filme com esse intervalo de tempo!"));
        return ResponseEntity.ok().body(year);
    }


    @GetMapping("get-generos")
    public ResponseEntity<Object> getGenero(){
        List<Genero> generos = new ArrayList<>();
        generos.add(new Genero(1, "Drama"));
        generos.add(new Genero(2, "Ficção Científica"));
        generos.add(new Genero(3, "Ação"));
        generos.add(new Genero(4, "Musical"));
        generos.add(new Genero(5, "Fantasia"));
        generos.add(new Genero(6, "Thriller"));
        generos.add(new Genero(7, "Comédia"));
        generos.add(new Genero(8, "Comédia Romance"));
        generos.add(new Genero(9, "Crime"));


        return ResponseEntity.ok().body(generos);
    }

    @GetMapping("get-thumb")
    public ResponseEntity<Object> getHostStatic(){
        String url = "http://"+ request.getServerName() +":"+request.getServerPort()+"/uploads/";
        return ResponseEntity.ok().body(url);
    }
    // fazer a F e G
}

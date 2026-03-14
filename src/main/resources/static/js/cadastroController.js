document.addEventListener("DOMContentLoaded", carregarGeneros())

function carregarGeneros(){
    const select = document.getElementById('genero')
    fetch("http://localhost:8080/apis/get-generos")
    .then(res => {
        res.json()
        .then(generos => {
            let opcoes = ""
            generos.forEach(genero => {
                opcoes += `<option value="${genero.genero}">${genero.genero}</option>`
            })
            select.innerHTML = opcoes
        })
    })
    .catch(error => {alert(error)})
}


function cadastrarFilme() {
    const movie = {}  //new Object()
    movie.titulo = document.forms[0].titulo.value
    movie.ano = document.forms[0].ano.value
    movie.categoria = document.forms[0].genero.value
    fetch("http://localhost:8080/apis/add-movie", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(movie)
    }).then(res =>{ 
        if(res.status === 200)
            return res.json().then(movie => alert(movie.titulo + " Cadastrado com Sucesso"))
        else{
            alert("Erro ao cadastrar filme")
        }
    })
    .catch(error => alert(error))
}

function cadastrarFilmePoster() {
    const fdados = document.getElementById('fdados')
    fetch("http://localhost:8080/apis/add-movie-poster", {
        method: "POST",
        body: new FormData(fdados)
    }).then(res =>{ 
        if(res.status === 200)
            return res.json()
        .then(() => {
            alert("Filme cadastrado com sucesso");
            document.forms[0].reset();
            window.location.href = "filmesPesq.html";
        })
        else{
            alert("Erro ao cadastrar filme")
        }
    })
    .catch(error => alert(error))
}
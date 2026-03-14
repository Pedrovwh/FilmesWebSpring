function carregarFilmeAleatorio(){
    const filme = document.getElementById('filme')
    fetch("http://localhost:8080/apis/random-movie")
    .then(res =>{
        res.json()
        .then(json => {
            linha = `<tr><td>${json.titulo}</td><td>${json.ano}</td><td>${json.categoria}</td></tr>`
            filme.innerHTML += linha
        })
    })
    .catch(Error =>{filme.innerHTML = Error})
}
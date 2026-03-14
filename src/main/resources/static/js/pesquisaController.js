function montarTabela(json){
    let tabela = "";
    const versao = new Date().getTime();
    json.forEach(filme => {
        let thumb = "Sem imagem";

        if (filme.poster && filme.poster !== "null") {
            thumb = `<img
                        onclick="abrirPopover('${filme.poster}')"
                        src="./uploads/thumb_${filme.poster}?v=${versao}"
                        style="width:80px; cursor:pointer;"
                        alt="Thumbnail do poster">`;
        }

        tabela += `<tr>
                    <td>${filme.titulo}</td>
                    <td>${filme.ano}</td>
                    <td>${filme.categoria}</td>
                    <td>${thumb}</td>
                  </tr>`;
    });

    return tabela;
}

function abrirPopover(filme){
    const overlay = document.getElementById('modal-overlay');
    const img = document.getElementById('poster');

    if(filme === 'null' || filme === null){
        img.alt = "Imagem não disponível";
        img.src = "";
    } else {
        img.src = `../uploads/${filme}?v=${new Date().getTime()}`;
    }

    overlay.style.display = 'flex';
}

function fecharPopover(){
    const overlay = document.getElementById('modal-overlay'); 
    overlay.style.display = 'none';
}


function pesquisarFilmes(){
    const filmes = document.getElementById('resultado')
    const pesq = document.getElementById('pesquisa').value
    fetch(`http://localhost:8080/apis/get-movies-filter?filter=${pesq}`)
    .then(res =>{
        if(res.status === 200)
           return res.json()
        .then(json => {
            filmes.innerHTML = montarTabela(json)
        })
        else
            alert("Não há resultado")
    })
    .catch(Error => alert(Error))
}

function pesquisarGeneros(){
    const filmes = document.getElementById('resultado')
    const genero = document.getElementById('genero').value
    if(genero === 'todos')
    {
        carregarFilmes()
    }
    else {
        fetch(`http://localhost:8080/apis/list-genre/${genero}`)
            .then(res => {
                res.json()
                    .then(filme => {
                        filmes.innerHTML = montarTabela(filme)
                    })
            })
            .catch(Error => alert(Error))
    }
}

function alternarCamposPesquisa() {
    const tipo = document.getElementById('tipoPesquisa').value;
    
    // Esconde todos os grupos primeiro
    document.getElementById('campo-nome').style.display = 'none';
    document.getElementById('campo-genero').style.display = 'none';
    document.getElementById('campo-ano').style.display = 'none';

    // Mostra o selecionado ou carrega todos
    if (tipo === 'nome') {
        document.getElementById('campo-nome').style.display = 'flex';
    } else if (tipo === 'genero') {
        document.getElementById('campo-genero').style.display = 'flex';
    } else if (tipo === 'ano') {
        document.getElementById('campo-ano').style.display = 'flex';
    } else {
        // Se escolher 'todos', limpa os filtros e recarrega a lista completa
        carregarFilmes();
    }
}

function pesquisarAno(){
    const filmes = document.getElementById('resultado')
    const min = document.getElementById('min').value
    const max = document.getElementById('max').value
    fetch(`http://localhost:8080/apis/list-year/${min}/${max}`)
        .then(res =>{
            if(res.status === 200)
                return res.json()
                    .then(listFilme => {
                        filmes.innerHTML = montarTabela(listFilme)
                    })
            else
                alert("Filmes não encontrados")
        })
        .catch(Error => alert(Error))
}

function carregarGeneros(){
    const select = document.getElementById('genero')
    fetch("http://localhost:8080/apis/get-generos")
        .then(res => {
            res.json()
                .then(generos => {
                    let opcoes = `<option value="todos">Todos</option>>`
                    generos.forEach(genero => {
                        opcoes += `<option value="${genero.genero}">${genero.genero}</option>`
                    })
                    select.innerHTML = opcoes
                })
        })
        .catch(error => {alert(error)})
}

function carregarFilmes(){
    const filmes = document.getElementById('resultado')
    fetch("http://localhost:8080/apis/get-movies")
    .then(res => {
        if(res.status === 200)
           return res.json()
        .then(json => {
            filmes.innerHTML = montarTabela(json)
    })
        else
            alert("Erro ao carregar filmes")
    })
    .catch(error => alert(error))
}
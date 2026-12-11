const btnAchats = document.getElementById('bouton-achats')
const btnVentes = document.getElementById('bouton-ventes')
const filtresAchats = document.getElementById('filtre-achats')
const filtresVentes = document.getElementById('filtre-ventes')

btnAchats.addEventListener('change', () => {
	filtresAchats.disabled = false;
	filtresVentes.disabled = true;
})

btnVentes.addEventListener('change', () => {
	filtresVentes.disabled = false;
	filtresAchats.disabled = true;
})
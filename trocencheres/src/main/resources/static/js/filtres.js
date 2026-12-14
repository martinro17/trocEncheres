const btnAchats = document.getElementById('bouton-achats')
const btnVentes = document.getElementById('bouton-ventes')

const filtresAchats = document.getElementById('filtre-achats')
const filtresVentes = document.getElementById('filtre-ventes')

if (btnAchats && btnVentes && filtresAchats && filtresVentes) {

    btnAchats.addEventListener('change', () => {
        filtresAchats.disabled = false;
        filtresAchats.hidden = false;

        filtresVentes.disabled = true;
        filtresVentes.hidden = true;
    });

    btnVentes.addEventListener('change', () => {
        filtresVentes.disabled = false;
        filtresVentes.hidden = false;

        filtresAchats.disabled = true;
        filtresAchats.hidden = true;
    });

}
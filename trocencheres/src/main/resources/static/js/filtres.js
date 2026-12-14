
const formFiltres = document.getElementById('form-filtres-personnels');

const btnAchats = document.getElementById('bouton-achats');
const btnVentes = document.getElementById('bouton-ventes');

const filtresAchats = document.getElementById('filtre-achats');
const filtresVentes = document.getElementById('filtre-ventes');

if (formFiltres && btnAchats && btnVentes && filtresAchats && filtresVentes) {

    // Affiche le bon menu au chargement de la page
    function actualiserAffichage() {

        if (btnAchats.checked) {
            filtresAchats.disabled = false;
            filtresAchats.hidden = false;

            filtresVentes.disabled = true;
            filtresVentes.hidden = true;

        } else {
            filtresVentes.disabled = false;
            filtresVentes.hidden = false;

            filtresAchats.disabled = true;
            filtresAchats.hidden = true;
        }
    }

    actualiserAffichage();

    // Changement entre Achats et Mes ventes
    btnAchats.addEventListener('change', () => {
        actualiserAffichage();
        formFiltres.submit();
    });

    btnVentes.addEventListener('change', () => {
        actualiserAffichage();
        formFiltres.submit();
    });

    // Changement de catégorie
    filtresAchats.addEventListener('change', () => {
        formFiltres.submit();
    });

    filtresVentes.addEventListener('change', () => {
        formFiltres.submit();
    });
}

const formFiltres = document.getElementById('form-filtres-personnels');
const btnAchats = document.getElementById('bouton-achats');
const btnVentes = document.getElementById('bouton-ventes');
const filtresAchats = document.getElementById('filtre-achats');
const filtresVentes = document.getElementById('filtre-ventes');

console.log("Formulaire :", formFiltres);
console.log("Bouton achats :", btnAchats);
console.log("Bouton ventes :", btnVentes);
console.log("Filtre achats :", filtresAchats);
console.log("Filtre ventes :", filtresVentes);

if (formFiltres && btnAchats && btnVentes && filtresAchats && filtresVentes) {

    console.log("Tous les éléments sont trouvés.");

    function actualiserAffichage() {
        if (btnAchats.checked) {
            filtresAchats.hidden = false;
            filtresVentes.hidden = true;
        } else {
            filtresVentes.hidden = false;
            filtresAchats.hidden = true;
        }
    }

    actualiserAffichage();

    btnAchats.addEventListener('change', () => {
        console.log("Clic sur Achats détecté");
        actualiserAffichage();
        formFiltres.requestSubmit();
    });

    btnVentes.addEventListener('change', () => {
        console.log("Clic sur Mes ventes détecté");
        actualiserAffichage();
        formFiltres.requestSubmit();
    });

    filtresAchats.addEventListener('change', () => {
        console.log("Changement filtre achats");
        formFiltres.requestSubmit();
    });

    filtresVentes.addEventListener('change', () => {
        console.log("Changement filtre ventes");
        formFiltres.requestSubmit();
    });

} else {

    console.log("Filtres personnels non disponibles : utilisateur non connecté.");

}

const motDePasse = document.getElementById('nouveauMotDePasse');
const confirmation = document.getElementById('confirmation');
const messageConfirmation = document.getElementById('messageConfirmation');

const criteres = {
    longueur: document.getElementById('longueur'),
    majuscule: document.getElementById('majuscule'),
    minuscule: document.getElementById('minuscule'),
    chiffre: document.getElementById('chiffre'),
    special: document.getElementById('special')
};

function verifierCritere(element, condition) {
    const texte = element.textContent.replace(/^[✅❌] /, '');

    element.textContent = (condition ? '✅ ' : '❌ ') + texte;
    element.classList.toggle('valide', condition);
    element.classList.toggle('invalide', !condition);
}

function verifierMotDePasse() {
    const valeur = motDePasse.value;

    verifierCritere(criteres.longueur, valeur.length >= 8 && valeur.length <= 20);
    verifierCritere(criteres.majuscule, /[A-Z]/.test(valeur));
    verifierCritere(criteres.minuscule, /[a-z]/.test(valeur));
    verifierCritere(criteres.chiffre, /[0-9]/.test(valeur));
    verifierCritere(criteres.special, /[^A-Za-z0-9]/.test(valeur));

    verifierConfirmation();
}

function verifierConfirmation() {
    const remplis = motDePasse.value !== '' && confirmation.value !== '';
    const identiques = motDePasse.value === confirmation.value;

    if (!remplis) {
        messageConfirmation.textContent = '';
        messageConfirmation.classList.remove('valide', 'invalide');
    } else if (identiques) {
        messageConfirmation.textContent = '✅ Les mots de passe correspondent.';
        messageConfirmation.classList.add('valide');
        messageConfirmation.classList.remove('invalide');
    } else {
        messageConfirmation.textContent = '❌ Les mots de passe ne correspondent pas.';
        messageConfirmation.classList.add('invalide');
        messageConfirmation.classList.remove('valide');
    }
}

motDePasse.addEventListener('input', verifierMotDePasse);
confirmation.addEventListener('input', verifierConfirmation);

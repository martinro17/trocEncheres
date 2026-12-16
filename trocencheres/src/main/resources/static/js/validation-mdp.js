
// Récupération des éléments présents sur la page
const motDePasse = document.querySelector('[data-password-input]');
const confirmation = document.getElementById('confirmation');
const messageConfirmation = document.getElementById('messageConfirmation');

const criteres = {
    longueur: document.querySelector('[data-rule="length"]'),
    majuscule: document.querySelector('[data-rule="uppercase"]'),
    chiffre: document.querySelector('[data-rule="digit"]'),
    special: document.querySelector('[data-rule="special"]')
};

const progression = document.getElementById('passwordProgress');
const texteProgression = document.getElementById('passwordProgressText');

// Vérifie les critères du mot de passe
function verifierMotDePasse() {

    if (!motDePasse) return;

    const valeur = motDePasse.value;

    const resultats = {
        longueur: valeur.length >= 8 && valeur.length <= 20,
        majuscule: /\p{Lu}/u.test(valeur),
        chiffre: /\p{Nd}/u.test(valeur),
        special: /[^\p{L}\p{Nd}\s]/u.test(valeur)
    };

    let nombreValides = 0;

    // Mise à jour visuelle de chaque critère
    Object.entries(resultats).forEach(([nom, valide]) => {

        const element = criteres[nom];

        if (!element) return;

        const texte = element.dataset.label;

        element.textContent = (valide ? '✓ ' : '○ ') + texte;

        element.classList.toggle('valide', valide);
        element.classList.toggle('invalide', !valide);

        if (valide) {
            nombreValides++;
        }
    });

    // Mise à jour de la progression
    if (progression) {
        progression.style.width = (nombreValides / 4 * 100) + '%';
    }

    if (texteProgression) {
        texteProgression.textContent = nombreValides + '/4 critères respectés';
    }

    verifierConfirmation();
}

// Vérifie que les deux mots de passe correspondent
function verifierConfirmation() {

    if (!motDePasse || !confirmation || !messageConfirmation) return;

    if (confirmation.value === '') {
        messageConfirmation.textContent = '';
        messageConfirmation.className = '';
        return;
    }

    if (motDePasse.value === confirmation.value) {
        messageConfirmation.textContent = '✓ Les mots de passe correspondent.';
        messageConfirmation.className = 'valide';
    } else {
        messageConfirmation.textContent = '✗ Les mots de passe ne correspondent pas.';
        messageConfirmation.className = 'invalide';
    }
}

// Afficher ou masquer le mot de passe
const boutonVisibilite = document.getElementById('togglePassword');

if (boutonVisibilite && motDePasse) {

    boutonVisibilite.addEventListener('click', () => {

        const visible = motDePasse.type === 'text';

        motDePasse.type = visible ? 'password' : 'text';

        boutonVisibilite.textContent = visible ? 'Afficher' : 'Masquer';

        boutonVisibilite.setAttribute('aria-pressed', String(!visible));

        boutonVisibilite.setAttribute(
            'aria-label',
            visible ? 'Afficher le mot de passe' : 'Masquer le mot de passe'
        );
    });
}

// Écoute des saisies
if (motDePasse) {
    motDePasse.addEventListener('input', verifierMotDePasse);
}

if (confirmation) {
    confirmation.addEventListener('input', verifierConfirmation);
}

// Initialisation à l'ouverture de la page
verifierMotDePasse();

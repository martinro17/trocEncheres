console.log("Le script inscription.js est chargé !");

const motDePasse = document.getElementById('motDePasse');
const confirmation = document.getElementById('confirmation');
const messageConfirmation = document.getElementById('messageConfirmation');

motDePasse.addEventListener('input', () => {
    verifierMotDePasse();
});

confirmation.addEventListener('input', () => {
    verifierMotDePasse();
});

function verifierMotDePasse() {

    const identiques = motDePasse.value === confirmation.value;
    const remplis = motDePasse.value !== '' && confirmation.value !== '';

    if (!remplis) {
        messageConfirmation.textContent = '';

    } else if (!identiques) {
        messageConfirmation.textContent = '❌ ' + messageMdpDifferent;
        messageConfirmation.style.color = 'red';

    } else {
        messageConfirmation.textContent = '✅ ' + messageMdpIdentique;
        messageConfirmation.style.color = 'green';
    }
}
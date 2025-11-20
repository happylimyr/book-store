async function removeFromBasket(bookId) {
    try {
        const response = await fetch(`/clients/basket/remove/${bookId}`, {
            method: 'POST'
        });
        if (response.ok) window.location.reload();
        else alert('Error: ' + await response.text());
    } catch (error) {
        console.error('Error:', error);
    }
}
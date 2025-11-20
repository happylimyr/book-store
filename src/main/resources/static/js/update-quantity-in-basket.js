   function updateQuantity(bookId, quantity) {
        fetch(`/clients/basket/update/${bookId}?quantity=${quantity}`, {
            method: 'POST',
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
//                alert('Error updating quantity');
                alert('⛔⛔⛔⛔⛔⛔⛔');
            }
        });
    }
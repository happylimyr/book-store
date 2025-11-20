    function addToBasket(bookName) {
        fetch(`/clients/basket/add/${encodeURIComponent(bookName)}`, {
            method: 'POST'
        }).then(response => {
            if (response.ok) {
//                alert('Added to basket!');
                alert('✅✅✅✅✅✅✅');
               // window.location.reload();
            } else {
//                alert('Error adding to basket');
                alert('⛔⛔⛔⛔⛔⛔⛔');
            }
        });
    }
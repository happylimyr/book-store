    function checkout() {
        fetch('/clients/checkout', {
            method: 'POST'
        }).then(response => {
            if (response.ok) {
//                alert('Purchase successful!');
                alert('✅✅✅✅✅✅✅');
                window.location.reload();
            } else {
                response.json().then(data => {
//                    alert(data.error || 'Error during checkout');
                    alert(data.error || '⛔⛔⛔⛔⛔⛔⛔');
                });
            }
        });
    }
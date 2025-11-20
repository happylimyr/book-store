    function confirmOrder(orderId) {
        fetch('/orders/confirm', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ id: orderId })
        })
        .then(res => {
            if (res.ok) {
                alert('✅✅✅✅✅✅✅');
//                alert("Order confirmed");
                location.reload();
            } else {
//                alert("Error confirming order");
                alert("⛔⛔⛔⛔⛔⛔⛔");

            }
        });
    }
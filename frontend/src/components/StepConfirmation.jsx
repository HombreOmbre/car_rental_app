export default function StepConfirmation({ rentalId, onHome }) {
    return (
        <div className='card' style={{ textAlign: 'center', padding: '60px 24px' }}>
            <h2 style={{ fontSize: '1.6rem', marginBottom: 24 }}>
                Dziękujemy za złożenie rezerwacji
            </h2>
            <p style={{ color: '#555', marginBottom: 40 }}>
                Numer twojej rezerwacji: {rentalId}
            </p>
            <button className='btn-primary' onClick={onHome}>
                Przejdź do strony głównej
            </button>
        </div>
    );
}
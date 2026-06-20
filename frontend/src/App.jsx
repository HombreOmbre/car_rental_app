import './App.css'
import {useEffect, useState} from "react";
import {getBranchCars, getClient, getClientRentals, getCompanies, makeReservation} from "./api.js";
import Stepper from "./components/Stepper.jsx";
import HomeScreen from "./components/HomeScreen.jsx";
import RentalsList from "./components/RentalsList.jsx";
import StepCompanySelection from "./components/StepCompanySelection.jsx";
import StepCarSelection from "./components/StepCarSelection.jsx";
import StepSummary from "./components/StepSummary.jsx";
import StepConfirmation from "./components/StepConfirmation.jsx";

const CLIENT_ID = 1;

function App() {
  const [screen, setScreen] = useState('home');
  const [step, setStep] = useState(1);
  const [client, setClient] = useState(null);
  const [companies, setCompanies] = useState([]);
  const [rentals, setRentals] = useState([]);
  const [selectedCompany, setSelectedCompany] = useState(null);
  const [selectedPickupBranch, setSelectedPickupBranch] = useState(null);
  const [selectedReturnBranch, setSelectedReturnBranch] = useState(null);
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');
  const [cars, setCars] = useState([]);
  const [selectedCar, setSelectedCar] = useState(null);
  const [rentalId, setRentalId] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    getClient(CLIENT_ID).then(setClient);
    getCompanies().then(setCompanies);
  }, []);

  const goToRentals = () => {
    getClientRentals(CLIENT_ID).then(data => {
      setRentals(data);
      setScreen('rentals');
    });
  };

  const goToWizard = () => {
    setStep(1);
    setSelectedCompany(null);
    setSelectedPickupBranch(null);
    setSelectedReturnBranch(null);
    setDateFrom('');
    setDateTo('');
    setCars([]);
    setSelectedCar(null);
    setRentalId(null);
    setError(null);
    setScreen('booking');
  };

  const handleSearchCars = () => {
    getBranchCars(selectedPickupBranch.id).then(data => {
      setCars(data);
      setStep(2);
    });
  };

  const handleFinalize = () => {
    const payload = {
      dateFrom,
      dateTo,
      clientId: CLIENT_ID,
      carId: selectedCar.id,
      pickupBranchId: selectedPickupBranch.id,
      returnBranchId: selectedReturnBranch.id,
    };
    makeReservation(payload)
        .then(rental => {
          setRentalId(rental.id);
          setStep(4);
        })
        .catch(e => setError(e?.message ?? 'Błąd rezerwacji'));
  };

  return (
      <div>
        <div className='header'><h1>Car Rental App</h1></div>
        {screen === 'booking' && <div className='subheader'>Zarezerwuj auto</div>}
        <div className='content'>
          {screen === 'home' && (
              <HomeScreen
                  client={client}
                  onRentals={goToRentals}
                  onReserve={goToWizard}
              />
          )}
          {screen === 'rentals' && (
              <RentalsList
                  rentals={rentals}
                  onBack={() => setScreen('home')}
              />
          )}
          {screen === 'booking' && (
              <>
                {step < 4 && <Stepper currentStep={step}/>}
                {error && <p style={{color: 'red', marginBottom: 12}}>{error}</p>}
                {step === 1 && (
                    <StepCompanySelection
                        companies={companies}
                        selectedCompany={selectedCompany}
                        setSelectedCompany={setSelectedCompany}
                        selectedPickupBranch={selectedPickupBranch}
                        setSelectedPickupBranch={setSelectedPickupBranch}
                        selectedReturnBranch={selectedReturnBranch}
                        setSelectedReturnBranch={setSelectedReturnBranch}
                        dateFrom={dateFrom} setDateFrom={setDateFrom}
                        dateTo={dateTo} setDateTo={setDateTo}
                        onBack={() => setScreen('home')}
                        onNext={handleSearchCars}
                    />
                )}
                {step === 2 && (
                    <StepCarSelection
                        cars={cars}
                        selectedCar={selectedCar}
                        setSelectedCar={setSelectedCar}
                        dateFrom={dateFrom}
                        dateTo={dateTo}
                        onBack={() => setStep(1)}
                        onNext={() => setStep(3)}
                    />
                )}
                {step === 3 && (
                    <StepSummary
                        selectedCompany={selectedCompany}
                        selectedPickupBranch={selectedPickupBranch}
                        selectedReturnBranch={selectedReturnBranch}
                        dateFrom={dateFrom}
                        dateTo={dateTo}
                        selectedCar={selectedCar}
                        onBack={() => setStep(2)}
                        onFinalize={handleFinalize}
                    />
                )}
                {step === 4 && (
                    <StepConfirmation
                        rentalId={rentalId}
                        onHome={() => setScreen('home')}
                    />
                )}
              </>
          )}
        </div>
      </div>
  );
}

export default App;

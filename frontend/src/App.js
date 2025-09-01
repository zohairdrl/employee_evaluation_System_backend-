import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import DashboardLayout from './Components/DashboardLayout';
import EmployeeFactorDialog from './Pages/EvaluationFactor';
import EmployeeGradingPage from './Pages/Grading';
import LandingPage from './Pages/Landing';
import PrivateRoute from './Routes/PrivateRoute';
import EvaluationCampaignPage from './Pages/EvaluationCampaign';
import EvaluationTargetPage from './Pages/EvaluationTarget';
import EmployeeEvaluationPage from './Pages/EmployeeEval';
import EmployeeEvaluationSetup from './Pages/EmployeeEvaluationSetup';



function App() {
  return (
      <Routes>
        <Route path="/" element={<LandingPage />} />

        {/* Protected Routes */}
       <Route path="/dashboard" element={<PrivateRoute><DashboardLayout/></PrivateRoute>}>
  <Route path="evaluation" element={<EmployeeFactorDialog/>} />
  <Route path="grading" element={<EmployeeGradingPage/>} />
  <Route path="campaign" element={<EvaluationCampaignPage/>}/>
  <Route path="evaluation-target" element={<EvaluationTargetPage/>}/>
  <Route path="employee-evaluation" element={<EmployeeEvaluationPage/>}/>
  {/* NEW: Employee Evaluation Setup page */}
  <Route path="EmployeeEvaluationSetup" element={<EmployeeEvaluationSetup/>} />
</Route>

      </Routes>
    
  );
}

export default App;

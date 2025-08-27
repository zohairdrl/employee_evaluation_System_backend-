import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { Menu, X, LogOut } from 'lucide-react'; // Optional: Lucide icons

const DashboardLayout = () => {
    const navigate = useNavigate();
    const [isSidebarOpen, setIsSidebarOpen] = useState(false);

    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/');
    };

    const toggleSidebar = () => {
        setIsSidebarOpen(!isSidebarOpen);
    };

    return (
        <div className="flex h-screen overflow-hidden">
            {/* Mobile Sidebar Overlay */}
            <div
                className={`fixed inset-0 bg-black bg-opacity-50 z-40 md:hidden transition-opacity ${isSidebarOpen ? 'block' : 'hidden'
                    }`}
                onClick={toggleSidebar}
            />

            {/* Sidebar */}
            <div
                className={`fixed z-50 top-0 left-0 h-full w-64 bg-gray-800 text-white p-4 transform transition-transform md:relative md:translate-x-0 ${isSidebarOpen ? 'translate-x-0' : '-translate-x-full'
                    }`}
            >
                <div className="flex justify-between items-center mb-6 md:hidden">
                    <h2 className="text-xl font-bold">Dashboard</h2>
                    <button onClick={toggleSidebar}>
                        <X className="text-white" />
                    </button>
                </div>

                <h2 className="text-xl font-bold mb-6 hidden md:block">Internal Dashboard</h2>
                <nav className="flex flex-col gap-4">
                     <Link to="campaign" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Evaluation Campaign</Link>
                    <Link to="evaluation" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Evaluation Factors</Link>
                    <Link to="grading" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Grading</Link>
                <Link to="EmployeeEvaluationSetup" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Employee Evaluation Setup</Link>

                    <Link to="evaluation-target" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Evaluation Target</Link>
                    <Link to="employee-evaluation" className="hover:text-blue-300" onClick={() => setIsSidebarOpen(false)}>Evaluation Evaluation</Link>
                    <button
                        onClick={handleLogout}
                        className="group flex items-center gap-2 text-red-500 border border-red-500 px-4 py-2 rounded-lg transition-all duration-300 hover:bg-red-500 hover:text-white"
                    >
                        Logout
                        <LogOut
                            className="w-4 h-4 transform transition-transform duration-300 group-hover:translate-x-1"
                        />
                    </button>
                </nav>
            </div>

            {/* Main Content */}
            <div className="flex-1 flex flex-col overflow-auto bg-gray-100">
                {/* Mobile Top Bar */}
                <div className="md:hidden bg-white p-4 shadow-md flex items-center justify-between">
                    <button onClick={toggleSidebar}>
                        <Menu className="text-gray-800" />
                    </button>
                    <h1 className="text-lg font-semibold">Internal Dashboard</h1>
                    <div style={{ width: '24px' }} /> {/* Empty space to balance menu icon */}
                </div>

                <div className="p-6 flex-1 overflow-auto">
                    <Outlet />
                </div>
            </div>
        </div>
    );
};

export default DashboardLayout;

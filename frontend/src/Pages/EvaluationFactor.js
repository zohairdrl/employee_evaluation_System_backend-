import React, { useState, useEffect } from 'react';
import Notification from '../Components/Notifications';

export default function EmployeeFactorDialog() {
  const [refreshKey, setRefreshKey] = useState(0); // 🔁 trigger for refetching

  const [factors, setFactors] = useState([]);
  const [selectedFactor, setSelectedFactor] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const rowsPerPage = 5;


  useEffect(() => {
    fetch("http://localhost:8080/api/factors/view")
      .then((res) => res.json())
      .then((data) => setFactors(data))
      .catch((err) => showNotification("error", "Network error or server is down."));
  }, [refreshKey]);


  //notifications
  const [notification, setNotification] = useState(null);

  const showNotification = (type, message) => {
    setNotification({ type, message });
  };




  const [newFactor, setNewFactor] = useState('');
  const [description, setDescription] = useState('');
  const [evaluationFor, setEvaluationFor] = useState('');
  const [viewMode, setViewMode] = useState('Active');

  const handleAddFactor = async () => {
    if (!newFactor || !evaluationFor) {
      showNotification("error", "Evaluation Factor and Group are required.");
      return;
    }

    const payload = {
      name: newFactor.trim(),
      description: description.trim(),
      evaluationGroup: evaluationFor.trim(),
    };
    console.log("Sending payload:", payload);

    try {
      const response = await fetch("http://localhost:8080/api/factors/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (response.ok) {
        showNotification("success", "Factor created successfully!");
        setRefreshKey(prev => prev + 1);
        // Reset form
        setNewFactor("");
        setDescription("");
        setEvaluationFor("");
        setViewMode("Active");
      } else {
        const text = await response.text(); // don't use json() directly
        let message = "Failed to create factor.";
        try {
          const errorData = JSON.parse(text);
          message = errorData.message || message;
        } catch (err) {
          message = text; // fallback if it's plain text
        }
        showNotification("error", message);
      }
    } catch (error) {
      console.error("Request failed:", error);
      showNotification("error", "Network error or server is down.");
    }
  };



  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 py-6 sm:px-6 lg:px-8">
          <h1 className="text-2xl font-bold text-gray-900">Employee Evaluation Portal</h1>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 py-6 sm:px-6 lg:px-8">
        <div className="bg-white rounded-lg shadow p-6 mb-6">
          <h2 className="text-xl font-semibold mb-4">Employee Factor Dialog</h2>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
            <div>
              <label htmlFor="factor" className="block text-sm font-medium text-gray-700 mb-1">
                Evaluation Factor
              </label>
              <input
                id="factor"
                type="text"
                className="w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 p-2 border"
                value={newFactor} onChange={(e) => setNewFactor(e.target.value)}
                placeholder="Enter evaluation factor"
              />
            </div>

            <div>
              <label htmlFor="evaluationFor" className="block text-sm font-medium text-gray-700 mb-1">
                Evaluation Group
              </label>
              <select
                id="evaluationFor"
                className="w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 p-2 border"
                value={evaluationFor} onChange={(e) => setEvaluationFor(e.target.value)}

              >
                <option value="">Select employee category</option>
                <option value="management">Management</option>
                <option value="staff">Staff</option>
                <option value="technical">Technical</option>
                <option value="all">All Employees</option>
              </select>
            </div>
          </div>

          <div className="mb-6">
            <label htmlFor="description" className="block text-sm font-medium text-gray-700 mb-1">
              Description
            </label>
            <textarea
              id="description"
              className="w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 p-2 border"
              rows="3"
              value={description} onChange={(e) => setDescription(e.target.value)}
              placeholder="Enter description"
            ></textarea>
          </div>

          {/* <div className="mb-6">
            <label className="block text-sm font-medium text-gray-700 mb-2">View Mode</label>
            <div className="flex space-x-4">
              <div className="flex items-center">
                <input
                  id="active"
                  name="viewMode"
                  type="radio"
                  className="h-4 w-4 text-blue-600 border-gray-300 focus:ring-blue-500"
                  checked={viewMode === 'Active'}
                  onChange={() => setViewMode('Active')}
                />
                <label htmlFor="active" className="ml-2 block text-sm text-gray-700">
                  Active
                </label>
              </div>
              <div className="flex items-center">
                <input
                  id="all"
                  name="viewMode"
                  type="radio"
                  className="h-4 w-4 text-blue-600 border-gray-300 focus:ring-blue-500"
                  checked={viewMode === 'All'}
                  onChange={() => setViewMode('All')}
                />
                <label htmlFor="all" className="ml-2 block text-sm text-gray-700">
                  All
                </label>
              </div>
            </div>
          </div> */}

          <div className="flex justify-end">
            <button
              type="button"
              onClick={handleAddFactor}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              Add Factor
            </button>
          </div>
        </div>

        {/* Evaluation Factors Table */}
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <div className="px-4 py-5 sm:px-6 bg-gray-50 border-b border-gray-200">
            <h3 className="text-lg font-medium leading-6 text-gray-900">Evaluation Factors</h3>
          </div>
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Name</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Description</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Group</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {factors
                  .slice((currentPage - 1) * rowsPerPage, currentPage * rowsPerPage)
                  .map((factor) => (
                    <tr
                      key={factor.id}
                      onClick={() => setSelectedFactor(factor)}
                      className="hover:bg-gray-100 cursor-pointer"
                    >
                      <td className="px-6 py-4 text-sm font-medium text-gray-900">{factor.name}</td>
                      <td className="px-6 py-4 text-sm text-gray-500">{factor.description}</td>
                      <td className="px-6 py-4 text-sm text-gray-500 capitalize">{factor.evaluationGroup}</td>
                    </tr>
                  ))}
              </tbody>
            </table>
            <div className="flex justify-center m-4 space-x-2">
              {Array.from({ length: Math.ceil(factors.length / rowsPerPage) }, (_, i) => (
                <button
                  key={i}
                  onClick={() => setCurrentPage(i + 1)}
                  className={`px-3 py-1 rounded-md ${currentPage === i + 1 ? "bg-blue-600 text-white" : "bg-gray-200 text-gray-800"}`}
                >
                  {i + 1}
                </button>
              ))}
            </div>
           {selectedFactor && (
  <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div className="bg-white p-6 rounded-lg max-w-md w-full shadow-lg">
      <h2 className="text-lg font-semibold mb-4">Edit Factor</h2>

      <div className="space-y-3">
        <div>
          <label className="text-sm font-medium">Name</label>
          <input
            id="update-name"
            type="text"
            defaultValue={selectedFactor.name}
            className="w-full mt-1 p-2 border border-gray-300 rounded"
          />
        </div>

        <div>
          <label className="text-sm font-medium">Description</label>
          <textarea
            id="update-description"
            defaultValue={selectedFactor.description}
            className="w-full mt-1 p-2 border border-gray-300 rounded"
          ></textarea>
        </div>

        <div>
          <label className="text-sm font-medium">Evaluation Group</label>
          <input
            id="update-group"
            type="text"
            defaultValue={selectedFactor.evaluationGroup}
            className="w-full mt-1 p-2 border border-gray-300 rounded"
          />
        </div>
      </div>

      <div className="mt-6 flex justify-between">
        <button
          onClick={() => setSelectedFactor(null)}
          className="px-4 py-2 bg-red-500 text-white rounded hover:bg-red-600"
        >
          Close
        </button>

        <button
          onClick={async () => {
            const name = document.getElementById("update-name").value || selectedFactor.name;
            const description = document.getElementById("update-description").value || selectedFactor.description;
            const evaluationGroup = document.getElementById("update-group").value || selectedFactor.evaluationGroup;

            const payload = {
              id: selectedFactor.id,
              name,
              description,
              status: selectedFactor.status ?? true,
              machineIp: selectedFactor.machineIp || "192.168.0.10",
              modifiedUserId: 1, // or dynamic if needed
              evaluationGroup,
            };

            try {
              const res = await fetch("http://localhost:8080/api/factors/update", {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload),
              });

              if (res.ok) {
                showNotification("success", "Factor updated successfully.");
                setSelectedFactor(null);
                setRefreshKey(prev => prev + 1); // ✅ refresh the list
              } else {
                const text = await res.text();
                try {
                  const err = JSON.parse(text);
                  showNotification("error", err.message || "Failed to update factor.");
                } catch {
                  showNotification("error", text || "Failed to update factor.");
                }
              }
            } catch (err) {
              showNotification("error", "Network error during update.");
              console.error(err);
            }
          }}
          className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
        >
          Update
        </button>
      </div>
    </div>
  </div>
)}


          </div>
        </div>
      </main>
      {notification && (
        <Notification
          type={notification.type}
          message={notification.message}
          onClose={() => setNotification(null)}
        />
      )}

    </div>
  );
}
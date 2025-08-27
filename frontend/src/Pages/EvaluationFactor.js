import React, { useState, useEffect } from "react";
import { Plus, FileText, Pencil, Trash2} from "lucide-react";
import Notification from "../Components/Notifications";

export default function EvaluationFactor() {
  const [factors, setFactors] = useState([]);
  const [selectedFactor, setSelectedFactor] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const rowsPerPage = 5;

  // form states
  const [newFactor, setNewFactor] = useState("");
  const [description, setDescription] = useState("");
  const [evaluationFor, setEvaluationFor] = useState("");
  const [factorType, setFactorType] = useState("Qualitative");
  const [marksLevel, setMarksLevel] = useState("");

  // edit modal states
  const [editType, setEditType] = useState("");
  const [editGroup, setEditGroup] = useState("");
  const [editName, setEditName] = useState("");
  const [editMarks, setEditMarks] = useState("");
  const [editDescription, setEditDescription] = useState("");

  const [notification, setNotification] = useState(null);

  const showNotification = (type, message) => {
    setNotification({ type, message });
    setTimeout(() => setNotification(null), 3000);
  };

  useEffect(() => {
    fetch("http://localhost:8080/api/factors/view")
      .then((res) => res.json())
      .then((data) => setFactors(data))
      .catch(() =>
        showNotification("error", "Network error or server is down.")
      );
  }, []);

  // When opening edit modal, initialize local state
  useEffect(() => {
    if (selectedFactor) {
      setEditType(selectedFactor.factorType || "Qualitative");
      setEditGroup(selectedFactor.evaluationGroup || "");
      setEditName(selectedFactor.name || "");
      setEditMarks(selectedFactor.marksLevel || "");
      setEditDescription(selectedFactor.description || "");
    }
  }, [selectedFactor]);

  return (
    <div className="max-w-6xl mx-auto">
      {notification && (
        <Notification type={notification.type} message={notification.message} />
      )}
      {/* Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">
          Employee Evaluation Portal
        </h1>
        <p className="text-gray-600 mt-2">
          Manage evaluation factors and criteria
        </p>
      </div>
      {/* Form Card */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-8 mb-8">
        <h2 className="text-xl font-semibold text-gray-900 mb-6">
          Employee Factor Configuration
        </h2>
        <form
          onSubmit={async (e) => {
            e.preventDefault();
            if (
              !newFactor ||
              !evaluationFor ||
              !factorType ||
              !marksLevel ||
              !description
            ) {
              showNotification("error", "All required fields must be filled.");
              return;
            }
            const payload = {
              factorType,
              evaluationGroup: evaluationFor,
              name: newFactor.trim(),
              marksLevel: marksLevel.trim(),
              description: description.trim(),
            };
            try {
              const response = await fetch(
                "http://localhost:8080/api/factors/create",
                {
                  method: "POST",
                  headers: { "Content-Type": "application/json" },
                  body: JSON.stringify(payload),
                }
              );
              if (response.ok) {
                showNotification("success", "Factor created successfully!");
                setFactors((prev) => [
                  ...prev,
                  { ...payload, id: Date.now() },
                ]);
                setFactorType("Qualitative");
                setEvaluationFor("");
                setNewFactor("");
                setMarksLevel("");
                setDescription("");
              } else {
                const text = await response.text();
                try {
                  const errorData = JSON.parse(text);
                  showNotification(
                    "error",
                    errorData.message || "Failed to create factor."
                  );
                } catch {
                  showNotification("error", text || "Failed to create factor.");
                }
              }
            } catch (error) {
              console.error("Request failed:", error);
              showNotification("error", "Network error or server is down.");
            }
          }}
          className="space-y-6"
        >
          {/* Factor Type + Employee Group */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Factor Type <span className="text-red-500">*</span>
              </label>
              <select
                value={factorType}
                onChange={(e) => setFactorType(e.target.value)}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="Qualitative">Qualitative</option>
                <option value="Quantitative">Quantitative</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Employee Group <span className="text-red-500">*</span>
              </label>
              <select
                value={evaluationFor}
                onChange={(e) => setEvaluationFor(e.target.value)}
                className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">Select employee category</option>
                <option value="officer">Officer</option>
                <option value="staff">Staff</option>
                <option value="technical">Technical</option>
                <option value="management">Management</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Factor Name <span className="text-red-500">*</span>
            </label>
            <input
              type="text"
              value={newFactor}
              onChange={(e) => setNewFactor(e.target.value)}
              placeholder="Enter evaluation factor name"
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Marks Level <span className="text-red-500">*</span>
            </label>
            <input
              type="text"
              value={marksLevel}
              onChange={(e) => setMarksLevel(e.target.value)}
              placeholder="Enter marks level (e.g., 5, 4, 3)"
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Description <span className="text-red-500">*</span>
            </label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Enter factor description"
              rows={4}
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 resize-none"
            />
          </div>
          <div className="flex justify-end">
            <button
              type="submit"
              className="inline-flex items-center gap-2 bg-blue-600 hover:bg-blue-700 text-white font-medium px-6 py-3 rounded-lg focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
            >
              <Plus className="w-5 h-5" />
              Add Factor
            </button>
          </div>
        </form>
      </div>
      {/* Table Card */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div className="px-8 py-6 border-b border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900">
            Evaluation Factors
          </h2>
          <p className="text-gray-600 mt-1">
            Manage and review configured evaluation factors
          </p>
        </div>
        <div className="p-6">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Sr. No
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Factor Type
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Employee Group
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Factor Name
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Marks Level
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Description
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-gray-200">
                {factors.length === 0 ? (
                  <tr>
                    <td colSpan={7} className="px-6 py-12 text-center text-gray-500">
                      <div className="flex flex-col items-center">
                        <FileText className="w-12 h-12 text-gray-300 mb-4" />
                        <p className="text-lg font-medium">
                          No evaluation factors configured
                        </p>
                        <p className="text-sm">
                          Add your first evaluation factor to get started
                        </p>
                      </div>
                    </td>
                  </tr>
                ) : (
                  factors
                    .slice(
                      (currentPage - 1) * rowsPerPage,
                      currentPage * rowsPerPage
                    )
                    .map((factor, index) => (
                      <tr key={factor.id} className="hover:bg-gray-50 transition-colors">
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                          {(currentPage - 1) * rowsPerPage + index + 1}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {factor.factorType}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {factor.evaluationGroup}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {factor.name}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-900">
                          {factor.marksLevel}
                        </td>
                        <td className="px-6 py-4 text-sm text-gray-600">
                          {factor.description}
                        </td>
                       <td className="px-6 py-4 text-sm flex gap-2">
  {/* Edit Button */}
  <button
    className="inline-flex items-center px-3 py-1 bg-yellow-500 text-white rounded hover:bg-yellow-600"
    onClick={() => setSelectedFactor(factor)}
  >
    <Pencil className="w-4 h-4 mr-1" />
    Edit
  </button>

  {/* Delete Button */}
  <button
    className="inline-flex items-center px-3 py-1 bg-red-500 text-white rounded hover:bg-red-600"
    onClick={async () => {
      if (!window.confirm("Are you sure you want to delete this factor?")) return;

      try {
        const res = await fetch(
          `http://localhost:8080/api/factors/delete/${factor.id}`,
          { method: "DELETE" }
        );

        if (res.ok) {
          showNotification("success", "Factor deleted successfully.");
          setFactors((prev) => prev.filter((f) => f.id !== factor.id));
        } else {
          const text = await res.text();
          try {
            const err = JSON.parse(text);
            showNotification("error", err.message || "Failed to delete factor.");
          } catch {
            showNotification("error", text || "Failed to delete factor.");
          }
        }
      } catch (err) {
        console.error(err);
        showNotification("error", "Network error during deletion.");
      }
    }}
  >
    <Trash2 className="w-4 h-4 mr-1" />
    Delete
  </button>
</td>

                      </tr>
                    ))
                )}
              </tbody>
            </table>
          </div>
          {/* Pagination */}
          <div className="flex justify-center m-4 space-x-2">
            {Array.from(
              { length: Math.ceil(factors.length / rowsPerPage) },
              (_, i) => (
                <button
                  key={i}
                  onClick={() => setCurrentPage(i + 1)}
                  className={`px-3 py-1 rounded-md ${
                    currentPage === i + 1
                      ? "bg-blue-600 text-white"
                      : "bg-gray-200 text-gray-800"
                  }`}
                >
                  {i + 1}
                </button>
              )
            )}
          </div>
        </div>
      </div>
      {/* Edit Modal */}
      {selectedFactor && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white p-8 rounded-xl max-w-lg w-full shadow-lg">
            <h2 className="text-xl font-semibold mb-6">Edit Evaluation Factor</h2>
            <div className="space-y-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Factor Type
                </label>
                <select
                  value={editType}
                  onChange={(e) => setEditType(e.target.value)}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                >
                  <option value="Qualitative">Qualitative</option>
                  <option value="Quantitative">Quantitative</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Employee Group
                </label>
                <select
                  value={editGroup}
                  onChange={(e) => setEditGroup(e.target.value)}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                >
                  <option value="officer">Officer</option>
                  <option value="staff">Staff</option>
                  <option value="technical">Technical</option>
                  <option value="management">Management</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Factor Name
                </label>
                <input
                  type="text"
                  value={editName}
                  onChange={(e) => setEditName(e.target.value)}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Marks Level
                </label>
                <input
                  type="text"
                  value={editMarks}
                  onChange={(e) => setEditMarks(e.target.value)}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Description
                </label>
                <textarea
                  value={editDescription}
                  onChange={(e) => setEditDescription(e.target.value)}
                  rows={4}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 resize-none"
                />
              </div>
            </div>
            <div className="mt-8 flex justify-between">
              <button
                onClick={() => setSelectedFactor(null)}
                className="px-6 py-3 bg-red-500 text-white rounded-lg hover:bg-red-600"
              >
                Close
              </button>
              <button
                onClick={async () => {
                  if (
                    !editType ||
                    !editGroup ||
                    !editName ||
                    !editMarks ||
                    !editDescription
                  ) {
                    showNotification("error", "All fields must be filled.");
                    return;
                  }
                  const payload = {
                    id: selectedFactor.id,
                    factorType: editType,
                    evaluationGroup: editGroup,
                    name: editName,
                    marksLevel: editMarks,
                    description: editDescription,
                    status: selectedFactor.status ?? true,
                    machineIp: selectedFactor.machineIp || "192.168.0.10",
                    modifiedUserId: 1,
                  };
                  try {
                    const res = await fetch(
                      "http://localhost:8080/api/factors/update",
                      {
                        method: "PUT",
                        headers: { "Content-Type": "application/json" },
                        body: JSON.stringify(payload),
                      }
                    );
                    if (res.ok) {
                      showNotification("success", "Factor updated successfully.");
                      setSelectedFactor(null);
                      setFactors((prev) =>
                        prev.map((f) =>
                          f.id === payload.id ? { ...f, ...payload } : f
                        )
                      );
                    } else {
                      const text = await res.text();
                      try {
                        const err = JSON.parse(text);
                        showNotification(
                          "error",
                          err.message || "Failed to update factor."
                        );
                      } catch {
                        showNotification(
                          "error",
                          text || "Failed to update factor."
                        );
                      }
                    }
                  } catch (err) {
                    showNotification("error", "Network error during update.");
                    console.error(err);
                  }
                }}
                className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700"
              >
                Update
              </button>
              
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
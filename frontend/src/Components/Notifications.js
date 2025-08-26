import React, { useEffect } from "react";

export default function Notification({ type, message, onClose }) {
  useEffect(() => {
    const timer = setTimeout(() => {
      onClose(); // auto close after 5 seconds
    }, 5000);
    return () => clearTimeout(timer);
  }, [onClose]);

  const bgColor = type === "success" ? "bg-green-100 text-green-800 border-green-400"
               : type === "error" ? "bg-red-100 text-red-800 border-red-400"
               : "bg-gray-100 text-gray-800 border-gray-400";

  return (
    <div className={`border px-4 py-3 rounded fixed top-5 right-5 shadow-lg z-50 ${bgColor}`}>
      <strong className="font-bold capitalize">{type}:</strong>
      <span className="block sm:inline ml-2">{message}</span>
    </div>
  );
}

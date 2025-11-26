import { useState, useRef } from 'react';
import { useMutation } from '@tanstack/react-query';
import { csvAPI } from '../../api/client';
import { Upload, Download, FileText, CheckCircle, XCircle, AlertCircle } from 'lucide-react';

const ImportExportPage = () => {
  const fileInputRef = useRef(null);
  const [dragActive, setDragActive] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(null);
  const [uploadResult, setUploadResult] = useState(null);

  const uploadMutation = useMutation({
    mutationFn: (file) => csvAPI.import(file),
    onSuccess: (response) => {
      setUploadResult({
        success: true,
        data: response.data,
      });
      setUploadProgress(null);
    },
    onError: (error) => {
      setUploadResult({
        success: false,
        error: error.response?.data?.message || error.message,
      });
      setUploadProgress(null);
    },
  });

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    
    const files = e.dataTransfer.files;
    if (files && files[0]) {
      handleFile(files[0]);
    }
  };

  const handleFileInput = (e) => {
    const files = e.target.files;
    if (files && files[0]) {
      handleFile(files[0]);
    }
  };

  const handleFile = (file) => {
    // Validate file type
    if (!file.name.endsWith('.csv')) {
      alert('Please upload a CSV file');
      return;
    }

    // Validate file size (max 10MB)
    if (file.size > 10 * 1024 * 1024) {
      alert('File size must be less than 10MB');
      return;
    }

    setUploadResult(null);
    setUploadProgress({ status: 'uploading', progress: 0 });
    uploadMutation.mutate(file);
  };

  const handleDownloadTemplate = async () => {
    try {
      const response = await csvAPI.downloadTemplate();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'customer_template.csv');
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (error) {
      alert('Failed to download template: ' + (error.response?.data?.message || error.message));
    }
  };

  const handleExportAll = async () => {
    try {
      const response = await csvAPI.export();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      const timestamp = new Date().toISOString().split('T')[0];
      link.setAttribute('download', `customers_export_${timestamp}.csv`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (error) {
      alert('Failed to export data: ' + (error.response?.data?.message || error.message));
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Import & Export</h1>
        <p className="text-gray-600 mt-1">
          Import customers from CSV or export existing data
        </p>
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="card bg-gradient-to-br from-blue-500 to-blue-600 text-white">
          <div className="flex items-center gap-4">
            <div className="w-16 h-16 rounded-full bg-white bg-opacity-20 flex items-center justify-center">
              <Download className="w-8 h-8" />
            </div>
            <div className="flex-1">
              <h3 className="text-xl font-bold mb-1">Download Template</h3>
              <p className="text-blue-100 text-sm mb-3">
                Get a CSV template with the correct format
              </p>
              <button
                onClick={handleDownloadTemplate}
                className="px-4 py-2 bg-white text-blue-600 rounded-lg hover:bg-blue-50 transition-colors font-medium"
              >
                Download Template
              </button>
            </div>
          </div>
        </div>

        <div className="card bg-gradient-to-br from-green-500 to-green-600 text-white">
          <div className="flex items-center gap-4">
            <div className="w-16 h-16 rounded-full bg-white bg-opacity-20 flex items-center justify-center">
              <FileText className="w-8 h-8" />
            </div>
            <div className="flex-1">
              <h3 className="text-xl font-bold mb-1">Export Data</h3>
              <p className="text-green-100 text-sm mb-3">
                Download all customers as CSV file
              </p>
              <button
                onClick={handleExportAll}
                className="px-4 py-2 bg-white text-green-600 rounded-lg hover:bg-green-50 transition-colors font-medium"
              >
                Export All Customers
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Upload Area */}
      <div className="card">
        <h2 className="text-xl font-bold text-gray-900 mb-4">Import Customers</h2>
        
        <div
          className={`border-2 border-dashed rounded-lg p-12 text-center transition-colors ${
            dragActive
              ? 'border-primary-500 bg-primary-50'
              : 'border-gray-300 bg-gray-50'
          }`}
          onDragEnter={handleDrag}
          onDragLeave={handleDrag}
          onDragOver={handleDrag}
          onDrop={handleDrop}
        >
          <Upload className="w-16 h-16 mx-auto mb-4 text-gray-400" />
          <p className="text-lg font-semibold text-gray-900 mb-2">
            Drop your CSV file here or click to browse
          </p>
          <p className="text-sm text-gray-600 mb-4">
            Supports CSV files up to 10MB
          </p>
          <input
            ref={fileInputRef}
            type="file"
            accept=".csv"
            onChange={handleFileInput}
            className="hidden"
          />
          <button
            onClick={() => fileInputRef.current?.click()}
            className="btn-primary"
          >
            Select File
          </button>
        </div>

        {/* Upload Progress */}
        {uploadProgress && (
          <div className="mt-6">
            <div className="flex items-center gap-3 mb-2">
              <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-primary-600"></div>
              <span className="text-gray-700">Uploading and processing...</span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-2">
              <div
                className="bg-primary-600 h-2 rounded-full transition-all duration-300"
                style={{ width: '50%' }}
              ></div>
            </div>
          </div>
        )}

        {/* Upload Result */}
        {uploadResult && (
          <div className={`mt-6 p-4 rounded-lg ${
            uploadResult.success
              ? 'bg-green-50 border border-green-200'
              : 'bg-red-50 border border-red-200'
          }`}>
            <div className="flex items-start gap-3">
              {uploadResult.success ? (
                <CheckCircle className="w-6 h-6 text-green-600 flex-shrink-0 mt-0.5" />
              ) : (
                <XCircle className="w-6 h-6 text-red-600 flex-shrink-0 mt-0.5" />
              )}
              <div className="flex-1">
                <h3 className={`font-semibold mb-2 ${
                  uploadResult.success ? 'text-green-900' : 'text-red-900'
                }`}>
                  {uploadResult.success ? 'Import Successful' : 'Import Failed'}
                </h3>
                
                {uploadResult.success ? (
                  <div className="space-y-2 text-sm text-green-800">
                    <p>✓ Successfully imported {uploadResult.data.successCount} customers</p>
                    {uploadResult.data.skippedCount > 0 && (
                      <p>⚠ Skipped {uploadResult.data.skippedCount} duplicate entries</p>
                    )}
                    {uploadResult.data.errors && uploadResult.data.errors.length > 0 && (
                      <div className="mt-3">
                        <p className="font-medium mb-1">Errors:</p>
                        <ul className="list-disc list-inside space-y-1">
                          {uploadResult.data.errors.slice(0, 5).map((error, index) => (
                            <li key={index} className="text-red-700">
                              Row {error.row}: {error.message}
                            </li>
                          ))}
                          {uploadResult.data.errors.length > 5 && (
                            <li className="text-red-700">
                              ... and {uploadResult.data.errors.length - 5} more errors
                            </li>
                          )}
                        </ul>
                      </div>
                    )}
                  </div>
                ) : (
                  <p className="text-sm text-red-800">{uploadResult.error}</p>
                )}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Instructions */}
      <div className="card bg-blue-50 border border-blue-200">
        <div className="flex gap-3">
          <AlertCircle className="w-6 h-6 text-blue-600 flex-shrink-0" />
          <div>
            <h3 className="font-semibold text-blue-900 mb-2">Import Instructions</h3>
            <ul className="text-sm text-blue-800 space-y-1 list-disc list-inside">
              <li>Download the template to ensure correct column format</li>
              <li>Required columns: Name, Tax Code, Department, Contact Person, Phone, Email, Address</li>
              <li>Optional columns: Business Sector, Annual Revenue, Employee Count, Status, Notes</li>
              <li>Department must match existing department names exactly</li>
              <li>Tax codes must be unique (duplicates will be skipped)</li>
              <li>Status values: ACTIVE, INACTIVE, or POTENTIAL</li>
              <li>Annual Revenue and Employee Count must be numbers</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ImportExportPage;

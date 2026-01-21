import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Header from './Header';
import UploadModal from './UploadModal';

export default function MainLayout() {
  const [isUploadModalOpen, setIsUploadModalOpen] = useState(false);

  const handleUploadClick = () => {
    setIsUploadModalOpen(true);
  };

  const handleCloseUploadModal = () => {
    setIsUploadModalOpen(false);
  };

  return (
    <div
      className="min-h-screen"
      style={{
        background: 'linear-gradient(180deg, #000000 0%, #0a0a0f 50%, #0d1117 100%)',
      }}
    >
      {/* Fixed Header */}
      <Header onUploadClick={handleUploadClick} />

      {/* Main Content Area - with padding for fixed header */}
      <main className="pt-16">
        <Outlet />
      </main>

      {/* Upload Modal */}
      <UploadModal isOpen={isUploadModalOpen} onClose={handleCloseUploadModal} />
    </div>
  );
}

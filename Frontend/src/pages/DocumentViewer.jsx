import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { documentApi } from '../api/endpoints';
import { apiError } from '../api/client';
import { Alert, Spinner } from '../components/common/ui';

export default function DocumentViewer() {
  const { id } = useParams();
  const [url, setUrl] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    let objectUrl;
    setUrl('');
    setError('');

    documentApi.download(id).then((file) => {
      if (!active) return;
      if (!['application/pdf', 'image/jpeg', 'image/png'].includes(file.type.toLowerCase())) {
        throw new Error('This document type cannot be displayed.');
      }
      objectUrl = URL.createObjectURL(file);
      setUrl(objectUrl);
    }).catch((err) => {
      if (active) setError(apiError(err, 'Could not open document.'));
    });

    return () => {
      active = false;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
    };
  }, [id]);

  if (error) return <Alert type="err">{error}</Alert>;
  if (!url) return <Spinner />;
  return <iframe title="Document viewer" src={url} style={{ display: 'block', width: '100%', height: '100vh', border: 0 }} />;
}

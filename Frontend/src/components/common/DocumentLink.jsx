import { Link } from 'react-router-dom';

export default function DocumentLink({ document }) {
  return (
    <Link to={`/documents/${encodeURIComponent(document.id)}/view`} target="_blank" rel="noopener noreferrer">
      {document.fileNameSafe}
    </Link>
  );
}

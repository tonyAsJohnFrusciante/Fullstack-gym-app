import { useState, useEffect } from "react";
import { getAllNews, createNews, updateNews, deleteNews } from "../../../api/newsApi";
import type { NewsPost} from "../../../api/newsApi";
import "./AdminNewsManagement.css";

const AdminNewsManagement = () => {
    const [news, setNews] = useState<NewsPost[]>([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    
    const [formData, setFormData] = useState({
        title: "",
        content: ""
    });

    const [success, setSuccess] = useState("");
    const [error, setError] = useState("");

    const showSuccess = (msg: string) => {
        setSuccess(msg);
        setTimeout(() => setSuccess(""), 3000);
    };

    const showError = (msg: string) => {
        setError(msg);
        setTimeout(() => setError(""), 5000);
    };

    const loadNews = async () => {
        try {
            setLoading(true);
            const data = await getAllNews();
            setNews(data);
        } catch (err) {
            showError("Failed to load news");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadNews();
    }, []);

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();

        if (!formData.title.trim() || !formData.content.trim()) {
            showError("Title and content are required");
            return;
        }

        try {
            if (editingId) {
                await updateNews(editingId, formData);
                showSuccess("News updated successfully!");
            } else {
                await createNews(formData);
                showSuccess("News created successfully!");
            }

            setFormData({ title: "", content: "" });
            setShowForm(false);
            setEditingId(null);
            await loadNews();
        } catch (err: any) {
            showError(err.response?.data?.message || "Operation failed");
        }
    };

    const handleEdit = (newsItem: NewsPost) => {
        setFormData({
            title: newsItem.title,
            content: newsItem.content
        });
        setEditingId(newsItem.id);
        setShowForm(true);
    };

    const handleDelete = async (id: number) => {
        if (!window.confirm("Are you sure you want to delete this news post?")) return;

        try {
            await deleteNews(id);
            showSuccess("News deleted successfully!");
            await loadNews();
        } catch (err: any) {
            showError(err.response?.data?.message || "Delete failed");
        }
    };

    const handleCancel = () => {
        setFormData({ title: "", content: "" });
        setEditingId(null);
        setShowForm(false);
    };

    const formatDate = (dateStr: string) => {
        const date = new Date(dateStr);
        return date.toLocaleDateString('en-GB', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    };

    if (loading) return <div className="admin-news-loading">Loading news...</div>;

    return (
        <div className="admin-view">
            <div className="admin-news-header">
                <div>
                    <h1 className="title">News Management</h1>
                </div>
                <button 
                    className="admin-btn-create-news" 
                    onClick={() => setShowForm(!showForm)}
                >
                    {showForm ? "Cancel" : "Create News"}
                </button>
            </div>

            {success && <div className="admin-news-alert admin-news-alert-success">{success}</div>}
            {error && <div className="admin-news-alert admin-news-alert-error">{error}</div>}

            {/* Create/Edit Form */}
            {showForm && (
                <div className="admin-news-form-card">
                    <h3>{editingId ? "Edit News Post" : "Create New Post"}</h3>
                    <form onSubmit={handleSubmit}>
                        <div className="admin-form-group">
                            <label>Title</label>
                            <input
                                type="text"
                                placeholder="Enter news title..."
                                value={formData.title}
                                onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                required
                            />
                        </div>

                        <div className="admin-form-group">
                            <label>Content</label>
                            <textarea
                                placeholder="Enter news content..."
                                value={formData.content}
                                onChange={(e) => setFormData({ ...formData, content: e.target.value })}
                                rows={6}
                                required
                            />
                        </div>

                        <div className="admin-form-actions">
                            <button type="button" className="admin-btn-cancel" onClick={handleCancel}>
                                Cancel
                            </button>
                            <button type="submit" className="admin-btn-submit">
                                {editingId ? "Update Post" : "Publish Post"}
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* News List */}
            <div className="admin-news-list">
                {news.length === 0 ? (
                    <div className="admin-news-empty-state">
                        Create your first post to get started!
                    </div>
                ) : (
                    news.map(item => (
                        <div key={item.id} className="admin-news-card">
                            <div className="admin-news-card-header">
                                <h3>{item.title}</h3>
                                <div className="admin-news-card-actions">
                                    <button 
                                        className="admin-btn-edit"
                                        onClick={() => handleEdit(item)}
                                    >
                                        Edit
                                    </button>
                                    <button 
                                        className="admin-btn-delete"
                                        onClick={() => handleDelete(item.id)}
                                    >
                                        Delete
                                    </button>
                                </div>
                            </div>
                            <p className="admin-news-content">{item.content}</p>
                            <div className="admin-news-meta">
                                <span className="admin-news-author">By {item.authorName}</span>
                                <span className="admin-news-date">{formatDate(item.createdAt)}</span>
                            </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
};

export default AdminNewsManagement;
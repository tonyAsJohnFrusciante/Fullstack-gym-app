import { useState, useEffect } from "react";
import { getAllNews } from "../../../api/newsApi";
import type {NewsPost} from "../../../api/newsApi";
import "./NewsFeed.css";

const NewsFeed = () => {
    const [news, setNews] = useState<NewsPost[]>([]);
    const [loading, setLoading] = useState(true);

    const loadNews = async () => {
        try {
            setLoading(true);
            const data = await getAllNews();
            setNews(data);
        } catch (err) {
            console.error("Failed to load news", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadNews();
    }, []);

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

    if (loading) return <div className="member-news-feed-loading">Loading news...</div>;

    return (
        <div className="member-news-feed">
            <div className="member-news-feed-header">
                <h2>News & Updates</h2>
            </div>

            {news.length === 0 ? (
                <div className="member-news-empty">
                    <div className="member-empty-icon">📰</div>
                    <h3>No news yet</h3>
                    <p>Check back later for updates!</p>
                </div>
            ) : (
                <div className="member-news-feed-list">
                    {news.map(item => (
                        <div key={item.id} className="member-news-post">
                            <div className="member-news-post-header">
                                <h3 className="member-news-title">{item.title}</h3>
                                <span className="member-news-time">{formatDate(item.createdAt)}</span>
                            </div>
                            <p className="member-news-text">{item.content}</p>
                            <div className="member-news-footer">
                                <span className="member-news-author">By {item.authorName}</span>
                                <span className="member-news-date">{formatDate(item.createdAt)}</span>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default NewsFeed;
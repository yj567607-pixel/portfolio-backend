// src/components/ContactForm.jsx
import { useState } from "react";
import { api } from "./client";

export default function ContactForm() {
  const [form, setForm] = useState({ name: "", email: "", subject: "", message: "" });
  const [status, setStatus] = useState({ loading: false, success: null, error: null });

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus({ loading: true, success: null, error: null });
    try {
      await api.submitContact(form);
      setStatus({ loading: false, success: "Message sent successfully!", error: null });
      setForm({ name: "", email: "", subject: "", message: "" });
    } catch (err) {
      setStatus({ loading: false, success: null, error: err.message });
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input name="name" placeholder="Your name" value={form.name} onChange={handleChange} required />
      <input name="email" type="email" placeholder="Your email" value={form.email} onChange={handleChange} required />
      <input name="subject" placeholder="Subject" value={form.subject} onChange={handleChange} required />
      <textarea name="message" placeholder="Message" value={form.message} onChange={handleChange} required />

      <button type="submit" disabled={status.loading}>
        {status.loading ? "Sending..." : "Send Message"}
      </button>

      {status.success && <p style={{ color: "green" }}>{status.success}</p>}
      {status.error && <p style={{ color: "red" }}>{status.error}</p>}
    </form>
  );
}

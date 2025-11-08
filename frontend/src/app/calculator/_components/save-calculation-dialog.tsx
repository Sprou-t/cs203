"use client";

import { useState } from "react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import { Loader2 } from "lucide-react";

interface SaveCalculationDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSave: (data: { calculationName: string; notes: string }) => Promise<void>;
  isDark?: boolean;
}

export function SaveCalculationDialog({
  open,
  onOpenChange,
  onSave,
  isDark = false,
}: SaveCalculationDialogProps) {
  const [calculationName, setCalculationName] = useState("");
  const [notes, setNotes] = useState("");
  const [error, setError] = useState("");
  const [isSaving, setIsSaving] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // Validation
    if (!calculationName.trim()) {
      setError("Calculation name is required");
      return;
    }

    setError("");
    setIsSaving(true);

    try {
      await onSave({
        calculationName: calculationName.trim(),
        notes: notes.trim(),
      });

      // Reset form and close dialog on success
      setCalculationName("");
      setNotes("");
      setError("");
      onOpenChange(false);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to save calculation"
      );
    } finally {
      setIsSaving(false);
    }
  };

  const handleCancel = () => {
    setCalculationName("");
    setNotes("");
    setError("");
    onOpenChange(false);
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent
        className={
          isDark ? "bg-gray-800 border-gray-600" : "bg-white border-gray-200"
        }
      >
        <DialogHeader>
          <DialogTitle className={isDark ? "text-white" : "text-gray-900"}>
            Save Calculation
          </DialogTitle>
          <DialogDescription
            className={isDark ? "text-gray-400" : "text-gray-500"}
          >
            Give your calculation a name and add optional notes for future
            reference.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit}>
          <div className="grid gap-4 py-4">
            {/* Calculation Name Field */}
            <div className="grid gap-2">
              <Label
                htmlFor="calculationName"
                className={isDark ? "text-gray-200" : "text-gray-700"}
              >
                Calculation Name <span className="text-red-500">*</span>
              </Label>
              <Input
                id="calculationName"
                placeholder="e.g., Electronics Import - Q4 2024"
                value={calculationName}
                onChange={(e) => {
                  setCalculationName(e.target.value);
                  if (error) setError("");
                }}
                disabled={isSaving}
                className={
                  isDark
                    ? "bg-gray-700 border-gray-600 text-white placeholder:text-gray-400"
                    : "bg-white border-gray-300 text-gray-900"
                }
                autoFocus
              />
              {error && <p className="text-sm text-red-500">{error}</p>}
            </div>

            {/* Notes Field */}
            <div className="grid gap-2">
              <Label
                htmlFor="notes"
                className={isDark ? "text-gray-200" : "text-gray-700"}
              >
                Notes <span className="text-gray-400 text-xs">(optional)</span>
              </Label>
              <Textarea
                id="notes"
                placeholder="Add any additional details or context..."
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                disabled={isSaving}
                className={
                  isDark
                    ? "bg-gray-700 border-gray-600 text-white placeholder:text-gray-400"
                    : "bg-white border-gray-300 text-gray-900"
                }
                rows={4}
              />
            </div>
          </div>

          <DialogFooter>
            <button
              type="button"
              onClick={handleCancel}
              disabled={isSaving}
              className={`px-4 py-2 text-sm font-medium rounded-lg border transition-all ${
                isDark
                  ? "bg-transparent text-gray-300 border-gray-600 hover:bg-gray-700"
                  : "bg-transparent text-gray-600 border-gray-300 hover:bg-gray-50"
              } ${
                isSaving ? "opacity-50 cursor-not-allowed" : "cursor-pointer"
              }`}
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSaving || !calculationName.trim()}
              className={`px-4 py-2 text-sm font-medium rounded-lg border-none transition-all text-white flex items-center gap-2 ${
                isSaving || !calculationName.trim()
                  ? "bg-gray-500 cursor-not-allowed"
                  : "bg-cyan-500 hover:bg-cyan-600 cursor-pointer"
              }`}
            >
              {isSaving && <Loader2 className="w-4 h-4 animate-spin" />}
              {isSaving ? "Saving..." : "Save Calculation"}
            </button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}

"use client";

import React, { useState, useEffect } from "react";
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

interface EditCalculationDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  currentName: string;
  currentNotes: string | null;
  onSave: (name: string, notes: string) => void;
  isSaving?: boolean;
}

export function EditCalculationDialog({
  open,
  onOpenChange,
  currentName,
  currentNotes,
  onSave,
  isSaving = false,
}: EditCalculationDialogProps) {
  const [name, setName] = useState(currentName);
  const [notes, setNotes] = useState(currentNotes || "");
  const [nameError, setNameError] = useState("");

  // Reset form when dialog opens
  useEffect(() => {
    if (open) {
      setName(currentName);
      setNotes(currentNotes || "");
      setNameError("");
    }
  }, [open, currentName, currentNotes]);

  const validateName = (value: string) => {
    if (!value.trim()) {
      setNameError("Name is required");
      return false;
    }
    setNameError("");
    return true;
  };

  const handleSave = () => {
    if (validateName(name)) {
      onSave(name.trim(), notes.trim());
    }
  };

  const handleNameChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value;
    setName(value);
    if (nameError) {
      validateName(value);
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent
        className="bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600"
      >
        <DialogHeader>
          <DialogTitle className="text-gray-900 dark:text-white">
            Edit Calculation
          </DialogTitle>
          <DialogDescription
            className="text-gray-500 dark:text-gray-400"
          >
            Update the name and notes for this calculation.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          <div className="space-y-2">
            <Label
              htmlFor="edit-name"
              className="text-gray-700 dark:text-gray-200"
            >
              Name <span className="text-red-500">*</span>
            </Label>
            <Input
              id="edit-name"
              placeholder="Enter calculation name"
              value={name}
              onChange={handleNameChange}
              onBlur={() => validateName(name)}
              disabled={isSaving}
              className={nameError ? "border-red-500" : ""}
            />
            {nameError && <p className="text-sm text-red-500">{nameError}</p>}
          </div>

          <div className="space-y-2">
            <Label
              htmlFor="edit-notes"
              className="text-gray-700 dark:text-gray-200"
            >
              Notes
            </Label>
            <Textarea
              id="edit-notes"
              placeholder="Add any notes about this calculation (optional)"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              disabled={isSaving}
              rows={4}
            />
          </div>
        </div>

        <DialogFooter>
          <button
            type="button"
            onClick={() => onOpenChange(false)}
            disabled={isSaving}
            className="px-4 py-2 text-sm font-medium border rounded-md transition-colors bg-white dark:bg-gray-700 text-gray-700 dark:text-white border-gray-300 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-600 disabled:opacity-50"
          >
            Cancel
          </button>
          <button
            type="button"
            onClick={handleSave}
            disabled={isSaving || !name.trim()}
            className="px-4 py-2 text-sm font-medium text-white bg-cyan-600 hover:bg-cyan-700 rounded-md transition-colors disabled:opacity-50 flex items-center gap-2"
          >
            {isSaving && <Loader2 className="w-4 h-4 animate-spin" />}
            {isSaving ? "Saving..." : "Save Changes"}
          </button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

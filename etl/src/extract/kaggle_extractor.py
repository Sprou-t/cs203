# -*- coding: utf-8 -*-
"""
Kaggle Data Extractor Module for Tariff Data ETL

This module handles downloading and loading data from Kaggle datasets.
Extracted from the original tariffdatacleaning.py file.
"""

import pandas as pd
import os
import glob
import chardet
import kagglehub
from typing import Optional, List
import logging

logger = logging.getLogger(__name__)


class KaggleExtractor:
    """Handles extraction of data from Kaggle datasets."""
    
    def __init__(self):
        self.downloaded_datasets = {}
    
    def download_dataset(self, dataset_name: str, force_download: bool = False) -> str:
        """
        Download a dataset from Kaggle.
        
        Args:
            dataset_name (str): Name of the Kaggle dataset (e.g., "wbdill/country-codes-iso-3166")
            force_download (bool): Whether to force re-download even if already exists
            
        Returns:
            str: Path to the downloaded dataset directory
            
        Raises:
            Exception: If dataset download fails
        """
        try:
            if dataset_name in self.downloaded_datasets and not force_download:
                logger.info(f"Using cached dataset: {dataset_name}")
                return self.downloaded_datasets[dataset_name]
            
            logger.info(f"Downloading dataset: {dataset_name}")
            path = kagglehub.dataset_download(dataset_name)
            self.downloaded_datasets[dataset_name] = path
            
            logger.info(f"Dataset downloaded to: {path}")
            return path
            
        except Exception as e:
            logger.error(f"Error downloading dataset {dataset_name}: {e}")
            raise
    
    def find_csv_file(self, dataset_path: str) -> str:
        """
        Find the first CSV file in a dataset directory.
        
        Args:
            dataset_path (str): Path to the dataset directory
            
        Returns:
            str: Path to the first CSV file found
            
        Raises:
            Exception: If no CSV file is found
        """
        try:
            csv_files = glob.glob(os.path.join(dataset_path, "*.csv"))
            if not csv_files:
                raise FileNotFoundError("No CSV file found in the downloaded directory")
            
            csv_file_path = csv_files[0]
            logger.info(f"Found CSV file: {csv_file_path}")
            return csv_file_path
            
        except Exception as e:
            logger.error(f"Error finding CSV file in {dataset_path}: {e}")
            raise
    
    def load_csv_from_dataset(self, dataset_name: str, encoding: Optional[str] = None) -> pd.DataFrame:
        """
        Download a Kaggle dataset and load its CSV file.
        
        Args:
            dataset_name (str): Name of the Kaggle dataset
            encoding (str, optional): Specific encoding to use. If None, will auto-detect.
            
        Returns:
            pd.DataFrame: Loaded data as a pandas DataFrame
        """
        try:
            # Download the dataset
            dataset_path = self.download_dataset(dataset_name)
            
            # Find the CSV file
            csv_file_path = self.find_csv_file(dataset_path)
            
            # Auto-detect encoding if not provided
            if encoding is None:
                with open(csv_file_path, 'rb') as f:
                    result = chardet.detect(f.read())
                    encoding = result['encoding']
                    confidence = result['confidence']
                    logger.info(f"Detected encoding: {encoding} with confidence: {confidence:.2f}")
            
            # Load the CSV file
            df = pd.read_csv(csv_file_path, encoding=encoding)
            logger.info(f"Successfully loaded {csv_file_path} with {len(df)} rows and {len(df.columns)} columns")
            
            return df
            
        except Exception as e:
            logger.error(f"Error loading CSV from dataset {dataset_name}: {e}")
            raise
    
    def get_available_files(self, dataset_path: str) -> List[str]:
        """
        Get list of all files in a dataset directory.
        
        Args:
            dataset_path (str): Path to the dataset directory
            
        Returns:
            List[str]: List of file paths in the dataset
        """
        try:
            files = glob.glob(os.path.join(dataset_path, "*"))
            return files
        except Exception as e:
            logger.error(f"Error getting files from {dataset_path}: {e}")
            return []


def load_country_codes() -> pd.DataFrame:
    """
    Convenience function to load country codes dataset from Kaggle.
    
    Returns:
        pd.DataFrame: Country codes data
    """
    extractor = KaggleExtractor()
    return extractor.load_csv_from_dataset("wbdill/country-codes-iso-3166")

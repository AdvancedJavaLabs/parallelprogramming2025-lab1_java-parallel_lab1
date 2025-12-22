import os
import glob
import pandas as pd
import matplotlib.pyplot as plt
import numpy as np

def plot_by_thread(df, filename):
    """Plot performance vs thread count."""
    plt.figure(figsize=(10, 6))
    plt.plot(df['threads'], df['time_ms'], marker='o', linewidth=2, markersize=8)
    plt.xlabel('Number of Threads', fontsize=12)
    plt.ylabel('Time (ms)', fontsize=12)
    plt.title('Parallel BFS Performance by Thread Count', fontsize=14, fontweight='bold')
    plt.grid(True, alpha=0.3)
    plt.xticks(df['threads'])
    
    # Add value labels on points
    for _, row in df.iterrows():
        plt.annotate(f"{row['time_ms']:.1f}", 
                    (row['threads'], row['time_ms']),
                    textcoords="offset points", 
                    xytext=(0,10), 
                    ha='center', fontsize=9)
    
    output_file = filename.replace('.csv', '_plot.png')
    plt.tight_layout()
    plt.savefig(output_file, dpi=300, bbox_inches='tight')
    print(f"  Saved: {output_file}")
    plt.close()

def plot_by_data_size(df, filename):
    """Plot performance vs data size (vertices)."""
    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))
    
    # Plot 1: Serial vs Parallel comparison
    ax1.plot(df['vertices'], df['serial_time_ms'], marker='o', linewidth=2, 
             markersize=8, label='Serial BFS', color='#2E86AB')
    ax1.plot(df['vertices'], df['parallel_time_ms'], marker='s', linewidth=2, 
             markersize=8, label='Parallel BFS', color='#A23B72')
    ax1.set_xlabel('Number of Vertices', fontsize=12)
    ax1.set_ylabel('Time (ms)', fontsize=12)
    ax1.set_title('BFS Performance: Serial vs Parallel', fontsize=13, fontweight='bold')
    ax1.set_xscale('log')
    ax1.set_yscale('log')
    ax1.legend(fontsize=11)
    ax1.grid(True, alpha=0.3, which='both')
    
    # Plot 2: Speedup
    speedup = df['serial_time_ms'] / df['parallel_time_ms']
    ax2.plot(df['vertices'], speedup, marker='D', linewidth=2, 
             markersize=8, color='#F18F01')
    ax2.axhline(y=1, color='r', linestyle='--', alpha=0.5, label='No speedup')
    ax2.set_xlabel('Number of Vertices', fontsize=12)
    ax2.set_ylabel('Speedup (Serial / Parallel)', fontsize=12)
    ax2.set_title('Parallel BFS Speedup', fontsize=13, fontweight='bold')
    ax2.set_xscale('log')
    ax2.legend(fontsize=11)
    ax2.grid(True, alpha=0.3, which='both')
    
    # Add value labels on speedup points
    for i, (_, row) in enumerate(df.iterrows()):
        if speedup.iloc[i] > 0:
            ax2.annotate(f"{speedup.iloc[i]:.2f}x", 
                        (row['vertices'], speedup.iloc[i]),
                        textcoords="offset points", 
                        xytext=(0,10), 
                        ha='center', fontsize=9)
    
    plt.tight_layout()
    output_file = filename.replace('.csv', '_plot.png')
    plt.savefig(output_file, dpi=300, bbox_inches='tight')
    print(f"  Saved: {output_file}")
    plt.close()

def main():
    """Main function to find and plot all BFS performance CSV files."""
    tmp_dir = 'tmp'
    
    if not os.path.exists(tmp_dir):
        print(f"Error: Directory '{tmp_dir}' not found!")
        return
    
    # Find all CSV files matching the pattern (handling both typo and correct spelling)
    patterns = [
        os.path.join(tmp_dir, '*bfs_perfomance*.csv'),  # typo version
        os.path.join(tmp_dir, '*bfs_performance*.csv')  # correct spelling
    ]
    
    csv_files = []
    for pattern in patterns:
        csv_files.extend(glob.glob(pattern))
    
    # Remove duplicates
    csv_files = list(set(csv_files))
    
    if not csv_files:
        print(f"No BFS performance CSV files found in '{tmp_dir}' directory!")
        return
    
    print(f"Found {len(csv_files)} CSV file(s) to plot:\n")
    
    for csv_file in sorted(csv_files):
        print(f"Processing: {csv_file}")
        try:
            df = pd.read_csv(csv_file)
            
            # Detect file type based on columns
            if 'threads' in df.columns and 'time_ms' in df.columns:
                print("  Type: Performance by thread count")
                plot_by_thread(df, csv_file)
            elif 'vertices' in df.columns and 'serial_time_ms' in df.columns and 'parallel_time_ms' in df.columns:
                print("  Type: Performance by data size")
                plot_by_data_size(df, csv_file)
            else:
                print(f"  Warning: Unknown CSV format. Columns: {list(df.columns)}")
                print(f"  Skipping...")
        
        except Exception as e:
            print(f"  Error processing {csv_file}: {e}")
        
        print()
    
    print("All plots generated successfully!")

if __name__ == '__main__':
    main()


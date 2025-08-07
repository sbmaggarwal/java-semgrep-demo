#!/bin/bash

echo "=================================="
echo "Semgrep Security Analysis Demo"
echo "=================================="
echo ""

# Check current branch
CURRENT_BRANCH=$(git branch --show-current)
echo "Current branch: $CURRENT_BRANCH"
echo ""

# Function to run semgrep scan
run_scan() {
    local branch=$1
    echo "Running Semgrep scan on '$branch' branch..."
    echo "----------------------------------------"
    
    git checkout $branch > /dev/null 2>&1
    
    # Run semgrep with our custom rules
    semgrep --config=.semgrep.yml src/ --severity ERROR --severity WARNING
    
    echo ""
    echo "=========================================="
    echo ""
}

# Save current branch
ORIGINAL_BRANCH=$CURRENT_BRANCH

# Run scan on vulnerable branch
run_scan "vulnerable"

# Run scan on fixed branch
run_scan "fixed"

# Return to original branch
git checkout $ORIGINAL_BRANCH > /dev/null 2>&1

echo "Analysis complete!"
echo ""
echo "Summary:"
echo "- The 'vulnerable' branch contains multiple security issues"
echo "- The 'fixed' branch has resolved these vulnerabilities"
echo ""
echo "You can also run Semgrep manually:"
echo "  semgrep --config=.semgrep.yml src/"
echo "Or use the auto rules:"
echo "  semgrep --config=auto src/"